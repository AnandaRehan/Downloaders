package com.ehan.downloaders.service

import android.content.Context
import com.ehan.downloaders.data.HistoryStore
import com.ehan.downloaders.data.Providers
import com.ehan.downloaders.data.TiktokRepository
import com.ehan.downloaders.download.DownloadEngine
import com.ehan.downloaders.download.InAppDownloadRequest
import com.ehan.downloaders.util.FileName
import com.ehan.downloaders.util.Format
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class DownloadDetectionResult {
    data class Success(val title: String, val fileName: String, val platform: String) : DownloadDetectionResult()
    data class Error(val message: String) : DownloadDetectionResult()
    object InvalidLink : DownloadDetectionResult()
}

/**
 * Processor untuk mengeksekusi pengunduhan otomatis dari Floating Pop-up
 * tanpa membuka aplikasi atau menampilkan dialog.
 * - Saat ini mendukung TikTok: foto slide / photo mode, serta video SD tanpa watermark
 *   (fallback ke versi watermark).
 * - Hasil yang berhasil masuk antrean juga dicatat ke riwayat (HistoryStore).
 */
class FloatingDownloadProcessor(private val context: Context) {
    private val historyStore = HistoryStore(context.applicationContext)

    suspend fun processClipboardText(rawText: String): DownloadDetectionResult = withContext(Dispatchers.IO) {
        val cleanText = rawText.trim() // : Boolean
        if (cleanText.isBlank()) {
            return@withContext DownloadDetectionResult.InvalidLink
        }

        // Teks dari tombol "Bagikan" biasanya berisi kalimat + URL.
        // Ambil URL TikTok-nya dulu agar deteksi provider tidak gagal.
        val targetUrl = TiktokRepository.extractTikTokUrl(cleanText) ?: cleanText
        val provider = Providers.detect(targetUrl)

        if (provider == null) {
            return@withContext DownloadDetectionResult.InvalidLink
        }
        if (!provider.enabled) {
            return@withContext DownloadDetectionResult.InvalidLink
        }
        when (provider.id) {
            "tiktok" -> {
                processTikTokDownload(targetUrl)
            }
            else -> return@withContext DownloadDetectionResult.InvalidLink
        }
    }

    private suspend fun processTikTokDownload(targetUrl: String): DownloadDetectionResult {
        return try {
            val result = TiktokRepository.fetch(url = targetUrl, isHd = false) // : com.ehan.downloaders.data.TiktokResponse
            val data = result.data // : com.ehan.downloaders.data.TiktokData
            if ((result.msg != "success" && result.code != 0) || data == null) {
                throw IllegalStateException(
                    result.msg ?: result.error ?: result.message ?: "Gagal mengambil data dari TikTok.",
                )
            }
            val baseId = TiktokRepository.getId(data)
            val author = data.author?.uniqueId?.takeIf { it.isNotBlank() }
            val title = TiktokRepository.getTitle(data)
        
            // Postingan slide / photo mode: unduh semua foto.
            val images = data.images.orEmpty().mapIndexedNotNull { index, rawUrl ->
                Format.safeUrl(rawUrl)?.let { (index + 1) to it }
            }
            if (images.isNotEmpty()) {
                var enqueuedCount = 0
                images.forEach { (position, imageUrl) ->
                    val fileName = FileName.build(
                        platform = "tiktok",
                        author = author,
                        title = title,
                        variant = "foto-$position",
                        extension = "jpg",
                    )
                    val enqueued = enqueueDownload(
                        type = "foto",
                        url = imageUrl,
                        fileName = fileName,
                        title = "$title (Foto $position)",
                        thumbnailUrl = imageUrl,
                        sourcePlatform = "TIKTOK",
                        mediaType = "IMAGE",
                        userOriginalUrl = targetUrl,
                    )
                    if (enqueued) enqueuedCount++
                }
                if (enqueuedCount == 0) {
                    return DownloadDetectionResult.Error("Gagal memasukkan foto ke antrean unduhan.")
                }

                runCatching {
                    historyStore.add(
                        title = title,
                        thumbnail = images.first().second,
                        platform = "tiktok",
                        sourceUrl = targetUrl,
                    )
                }

                return DownloadDetectionResult.Success(
                    title = title,
                    fileName = FileName.build(
                        platform = "tiktok",
                        author = author,
                        title = title,
                        variant = "foto-1..${images.size}",
                        extension = "jpg",
                    ),
                    platform = "TIKTOK",
                )
            }

            // Video Biasa Tanpa Watermark (SD No-Watermark via data.play)
            var tipe = "sd"
            val playUrl = run {
                var _playUrl = data.play?.takeIf { it.isNotBlank() }
                if (_playUrl == null) {
                    tipe = "wm"
                    _playUrl = data.wmplay?.takeIf { it.isNotBlank() }
                }
                _playUrl
            } // : String?
            if (playUrl.isNullOrBlank()) {
                return DownloadDetectionResult.Error("Link unduhan video TikTok tidak ditemukan")
            }

            val fileName = FileName.build(
                platform = "tiktok",
                author = author,
                title = title,
                variant = tipe,
                extension = "mp4",
            )
            val enqueued = enqueueDownload(
                type = tipe,
                url = playUrl,
                fileName = fileName,
                title = title,
                thumbnailUrl = data.cover ?: data.originCover,
                sourcePlatform = "TIKTOK",
                mediaType = "VIDEO",
                userOriginalUrl = targetUrl
            )
            if (!enqueued) {
                return DownloadDetectionResult.Error("Gagal memasukkan video ke antrean unduhan.")
            }

            // Simpan ke riwayat yang sama dengan MainViewModel agar muncul di tab Histori.
            runCatching {
                historyStore.add(
                    title = title,
                    thumbnail = data.cover ?: data.originCover,
                    platform = "tiktok",
                    sourceUrl = targetUrl,
                )
            }

            DownloadDetectionResult.Success(
                title = title,
                fileName = fileName,
                platform = "TIKTOK"
            )
        } catch (e: Exception) {
            DownloadDetectionResult.Error("Kesalahan TikTok: ${e.message ?: "Koneksi terputus"}")
        }
    }

    private fun enqueueDownload(
        type: String,
        url: String,
        fileName: String,
        title: String,
        thumbnailUrl: String?,
        sourcePlatform: String,
        mediaType: String,
        userOriginalUrl: String
    ): Boolean {
        return try {
            val request = InAppDownloadRequest(
                url = url,
                fileName = fileName,
                title = listOfNotNull(
                    sourcePlatform,
                    type.uppercase(),
                    title.ifBlank { null },
                ).joinToString(" · "),
                mimeType = when (mediaType.uppercase()) {
                    "VIDEO" -> "video/mp4"
                    "AUDIO" -> "audio/mpeg"
                    "IMAGE" -> "image/jpeg"
                    else -> "application/octet-stream"
                },
                mediaType = mediaType.uppercase(),
                source = sourcePlatform,
                thumbnailUrl = thumbnailUrl,
                sourceUrl = userOriginalUrl,
            )

            // Coba jaga unduhan tetap hidup lewat foreground service. Jika
            // Android menolak peluncuran dari latar belakang, layanan bubble
            // yang sedang aktif tetap menjaga proses aplikasi.
            DownloadEngine.enqueue(
                context = context,
                requests = listOf(request),
                startService = true,
            ).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }
}
