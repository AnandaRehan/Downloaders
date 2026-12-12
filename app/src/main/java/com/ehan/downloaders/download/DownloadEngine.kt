package com.ehan.downloaders.download

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.data.AppRuntimeSettings
import com.ehan.downloaders.data.DownloadItem
import com.ehan.downloaders.data.GalleryDatabase
import com.ehan.downloaders.util.DownloadFolder
import com.ehan.downloaders.util.FileName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/**
 * Mesin unduhan internal aplikasi.
 *
 * Tidak memakai [android.app.DownloadManager] sehingga tidak ada lagi aplikasi
 * download bawaan yang terbuka. Semua progres dibagikan melalui [downloads]
 * dan ditampilkan langsung di tab Unduhan.
 */
object DownloadEngine {

    private const val BUFFER_SIZE = 64 * 1024
    private const val PROGRESS_INTERVAL_MS = 200L
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gate = ConcurrencyGate(AppConfig.DEFAULT_CONCURRENT_DOWNLOADS)
    private val jobs = ConcurrentHashMap<String, Job>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val _downloads = MutableStateFlow<List<InAppDownload>>(emptyList())
    val downloads: StateFlow<List<InAppDownload>> = _downloads.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    fun attach(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    /**
     * Ubah berapa banyak unduhan yang boleh berjalan bersamaan.
     * Nilai langsung diterapkan; unduhan yang sedang antre akan dijalankan
     * begitu ada slot tersedia.
     */
    fun setMaxConcurrent(value: Int) {
        gate.setLimit(
            value.coerceIn(
                AppConfig.MIN_CONCURRENT_DOWNLOADS,
                AppConfig.MAX_CONCURRENT_DOWNLOADS,
            ),
        )
    }

    /**
     * Masukkan satu atau beberapa unduhan ke antrean.
     *
     * @param startService aktifkan layanan latar depan agar unduhan tetap jalan
     * saat aplikasi ditinggalkan. Floating bubble tidak perlu memanggil ini
     * karena layanannya sendiri sudah menjaga proses tetap hidup.
     */
    fun enqueue(
        context: Context,
        requests: List<InAppDownloadRequest>,
        startService: Boolean = true,
    ): List<String> {
        attach(context)
        if (requests.isEmpty()) return emptyList()

        // Kunci folder saat diantrekan agar perubahan pengaturan di tengah
        // proses tidak memindahkan berkas yang sedang berjalan.
        val storageFolder = AppRuntimeSettings.downloadSubfolder
        val tasks = requests.map { request ->
            InAppDownload(
                id = request.id,
                url = request.url,
                fileName = request.fileName,
                title = request.title,
                mimeType = request.mimeType,
                mediaType = request.mediaType,
                source = request.source,
                thumbnailUrl = request.thumbnailUrl,
                sourceUrl = request.sourceUrl,
                storageFolder = storageFolder,
            )
        }

        _downloads.update { current -> current + tasks }
        tasks.forEach(::start)
        if (startService) {
            MediaDownloadService.start(context)
        }
        return tasks.map { it.id }
    }

    fun cancel(id: String) {
        val task = find(id) ?: return
        if (!task.isActive) return
        update(id) {
            it.copy(
                status = InAppDownloadStatus.CANCELED,
                speedBytesPerSec = 0L,
                finishedAt = System.currentTimeMillis(),
            )
        }
        jobs.remove(id)?.cancel()
    }

    fun cancelAll() {
        _downloads.value.filter { it.isActive }.forEach { cancel(it.id) }
    }

    fun retry(context: Context, id: String): Boolean {
        val task = find(id) ?: return false
        if (task.isActive) return false

        val reset = task.copy(
            status = InAppDownloadStatus.QUEUED,
            bytesDownloaded = 0L,
            totalBytes = 0L,
            speedBytesPerSec = 0L,
            progress = 0f,
            savedUri = null,
            savedPath = null,
            error = null,
            finishedAt = null,
        )
        update(id) { reset }
        start(reset)
        MediaDownloadService.start(context)
        return true
    }

    /** Hapus item yang sudah selesai/gagal dari daftar (berkas tetap tersimpan). */
    fun remove(id: String) {
        if (find(id)?.isActive == true) cancel(id)
        _downloads.update { current -> current.filterNot { it.id == id } }
    }

    fun clearFinished() {
        _downloads.update { current -> current.filter { it.isActive } }
    }

    /**
     * Buka berkas hasil unduhan dengan aplikasi pemutar yang sesuai.
     * @return pesan kesalahan, atau null jika berhasil.
     */
    fun open(context: Context, id: String): String? {
        val task = find(id) ?: return "Unduhan tidak ditemukan."
        val uri = task.savedUri?.takeIf { it.isNotBlank() }
            ?: return "Berkas belum tersedia."

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(uri), task.mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            null
        }.getOrElse {
            "Tidak ada aplikasi yang bisa membuka berkas ini."
        }
    }

    private fun find(id: String): InAppDownload? =
        _downloads.value.firstOrNull { it.id == id }

    private fun start(task: InAppDownload) {
        val job = scope.launch {
            gate.withPermit {
                runDownload(task)
            }
        }
        jobs[task.id] = job
        job.invokeOnCompletion { jobs.remove(task.id, job) }
    }

    private suspend fun runDownload(task: InAppDownload) {
        val latest = find(task.id) ?: return
        if (latest.status == InAppDownloadStatus.CANCELED) return

        update(task.id) {
            it.copy(
                status = InAppDownloadStatus.DOWNLOADING,
                bytesDownloaded = 0L,
                totalBytes = 0L,
                speedBytesPerSec = 0L,
                progress = 0f,
                error = null,
                savedUri = null,
                savedPath = null,
                finishedAt = null,
            )
        }

        var outputStream: OutputStream? = null
        var targetUri: Uri? = null
        var targetFile: File? = null
        var downloadedTotal = 0L

        try {
            val requestBuilder = Request.Builder()
                .url(task.url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "*/*")
            if (task.source.equals("tiktok", ignoreCase = true) ||
                task.url.contains("tiktok", ignoreCase = true)
            ) {
                requestBuilder.header("Referer", "https://www.tiktok.com/")
            }
            val request = requestBuilder.build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Server menolak unduhan (HTTP ${response.code}).")
                }
                val body = response.body ?: throw IOException("Isi media kosong.")
                val total = body.contentLength()
                val mime = task.mimeType.ifBlank {
                    response.header("Content-Type")?.substringBefore(';')?.trim()
                        ?: "application/octet-stream"
                }
                val destination = createDestination(task, mime)
                targetUri = destination.uri
                targetFile = destination.file
                val output = destination.output
                outputStream = output

                body.byteStream().use { input ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var lastEmit = 0L
                    var lastBytes = 0L

                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break

                        output.write(buffer, 0, read)
                        downloadedTotal += read

                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= PROGRESS_INTERVAL_MS) {
                            val elapsed = (now - lastEmit).coerceAtLeast(1L)
                            val speed = ((downloadedTotal - lastBytes) * 1000L) / elapsed
                            updateProgress(task.id, downloadedTotal, total, speed)
                            lastEmit = now
                            lastBytes = downloadedTotal
                        }
                    }
                }

                output.flush()
                output.close()
                outputStream = null
            }

            val uri = targetUri ?: throw IOException("Lokasi penyimpanan tidak tersedia.")
            val savedFile = targetFile
            targetUri = finalizeDestination(uri)
            targetFile = null

            val storageFolder = DownloadFolder.normalize(task.storageFolder)
            val savedPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                "${Environment.DIRECTORY_DOWNLOADS}/$storageFolder/${task.fileName}"
            } else {
                savedFile?.absolutePath
                    ?: "${Environment.DIRECTORY_DOWNLOADS}/$storageFolder/${task.fileName}"
            }

            update(task.id) {
                it.copy(
                    status = InAppDownloadStatus.COMPLETED,
                    bytesDownloaded = if (downloadedTotal > 0) downloadedTotal else it.bytesDownloaded,
                    totalBytes = if (it.totalBytes > 0) it.totalBytes else downloadedTotal,
                    progress = 1f,
                    speedBytesPerSec = 0L,
                    savedUri = targetUri.toString(),
                    savedPath = savedPath,
                    error = null,
                    finishedAt = System.currentTimeMillis(),
                )
            }

            persistToGallery(task, targetUri.toString())
        } catch (e: CancellationException) {
            closeQuietly(outputStream)
            cleanupDestination(appContext, targetUri, targetFile)
            update(task.id) {
                it.copy(
                    status = InAppDownloadStatus.CANCELED,
                    speedBytesPerSec = 0L,
                    finishedAt = System.currentTimeMillis(),
                )
            }
            throw e
        } catch (e: Exception) {
            closeQuietly(outputStream)
            cleanupDestination(appContext, targetUri, targetFile)
            update(task.id) {
                it.copy(
                    status = InAppDownloadStatus.FAILED,
                    speedBytesPerSec = 0L,
                    error = e.message?.takeIf { msg -> msg.isNotBlank() }
                        ?: "Unduhan gagal. Periksa koneksi internet.",
                    finishedAt = System.currentTimeMillis(),
                )
            }
        }
    }

    private fun updateProgress(id: String, downloaded: Long, total: Long, speed: Long) {
        update(id) {
            it.copy(
                bytesDownloaded = downloaded,
                totalBytes = if (total > 0) total else it.totalBytes,
                speedBytesPerSec = speed,
                progress = if (total > 0) {
                    (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                },
            )
        }
    }

    private fun update(id: String, transform: (InAppDownload) -> InAppDownload) {
        _downloads.update { current ->
            current.map { item -> if (item.id == id) transform(item) else item }
        }
    }

    private data class Destination(
        val uri: Uri,
        val output: OutputStream,
        val file: File? = null,
    )

    private fun createDestination(task: InAppDownload, mime: String): Destination {
        val context = appContext ?: throw IOException("Konteks aplikasi belum siap.")
        val fileName = safeFileName(task.fileName, mime)
        val storageFolder = DownloadFolder.normalize(task.storageFolder)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    "${Environment.DIRECTORY_DOWNLOADS}/$storageFolder",
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val collection = MediaStore.Downloads.getContentUri(
                MediaStore.VOLUME_EXTERNAL_PRIMARY,
            )
            val uri = context.contentResolver.insert(collection, values)
                ?: throw IOException(
                    "Tidak bisa membuat berkas di Downloads/$storageFolder.",
                )
            val output = context.contentResolver.openOutputStream(uri)
                ?: run {
                    runCatching { context.contentResolver.delete(uri, null, null) }
                    throw IOException("Tidak bisa membuka berkas tujuan.")
                }
            return Destination(uri = uri, output = output)
        }

        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, Environment.DIRECTORY_DOWNLOADS)
        val dir = File(baseDir, storageFolder).apply { mkdirs() }
        val file = uniqueFile(dir, fileName)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        return Destination(uri = uri, output = FileOutputStream(file), file = file)
    }

    private fun finalizeDestination(uri: Uri): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            runCatching {
                appContext?.contentResolver?.update(uri, values, null, null)
            }
        }
        return uri
    }

    private fun cleanupDestination(context: Context?, uri: Uri?, file: File?) {
        if (uri != null) {
            runCatching { context?.contentResolver?.delete(uri, null, null) }
        }
        file?.let { runCatching { if (it.exists()) it.delete() } }
    }

    private fun closeQuietly(output: OutputStream?) {
        runCatching { output?.close() }
    }

    private fun safeFileName(raw: String, mime: String): String {
        val cleaned = FileName.cleanFileName(raw)
        return FileName.withExtension(cleaned, FileName.extensionForMime(mime))
    }

    private fun uniqueFile(dir: File, fileName: String): File {
        var candidate = File(dir, fileName)
        if (!candidate.exists()) return candidate

        val base = fileName.substringBeforeLast('.', fileName)
        val extension = fileName.substringAfterLast('.', "")
        var index = 2
        while (candidate.exists()) {
            val name = if (extension.isBlank()) {
                "$base ($index)"
            } else {
                "$base ($index).$extension"
            }
            candidate = File(dir, name)
            index++
        }
        return candidate
    }

    private suspend fun persistToGallery(task: InAppDownload, savedUri: String) {
        val context = appContext ?: return
        if (savedUri.isBlank()) return
        runCatching {
            GalleryDatabase.get(context).downloadDao().insert(
                DownloadItem(
                    title = task.title,
                    filePath = savedUri,
                    thumbnailUrl = task.thumbnailUrl,
                    type = task.mediaType.lowercase(),
                    source = task.source.lowercase(),
                    timestamp = System.currentTimeMillis(),
                    sourceUrl = task.sourceUrl,
                ),
            )
        }
    }
}
