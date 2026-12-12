package com.ehan.downloaders.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileNotFoundException

/**
 * Lokasi berkas galeri.
 *
 * `DownloadItem.filePath` tidak selalu berupa path file di disk: di Android 10+
 * isinya `content://media/...` (MediaStore) dan di versi lama
 * `content://<pkg>.fileprovider/...`. Semua pengecekan keberadaan berkas harus
 * lewat objek ini agar konsisten dengan cara [com.ehan.downloaders.download.DownloadEngine]
 * menyimpan berkas.
 */
object MediaFiles {

    /** Ubah [filePath] menjadi Uri yang bisa dibuka, atau null jika berkas tidak ada. */
    fun resolve(context: Context, filePath: String): Uri? {
        if (filePath.isBlank()) return null

        if (filePath.startsWith("content://", ignoreCase = true)) {
            return Uri.parse(filePath)
        }

        val file = resolveFile(context, filePath) ?: return null
        if (!file.exists()) return null

        return try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (_: IllegalArgumentException) {
            // Path di luar root FileProvider. Di API 24+ ini berisiko
            // FileUriExposedException, jadi lebih aman dianggap gagal.
            null
        }
    }

    /** True jika berkas untuk [filePath] masih ada di penyimpanan. */
    fun exists(context: Context, filePath: String): Boolean {
        if (filePath.isBlank()) return false

        if (filePath.startsWith("content://", ignoreCase = true)) {
            return contentExists(context, Uri.parse(filePath))
        }

        return resolveFile(context, filePath)?.exists() == true
    }

    private fun resolveFile(context: Context, filePath: String): File? {
        if (filePath.startsWith("file://", ignoreCase = true)) {
            return Uri.parse(filePath).path?.let { File(it) }
        }

        if (filePath.startsWith("/")) return File(filePath)

        val publicFile = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            filePath,
        )
        if (publicFile.exists()) return publicFile

        val appDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, Environment.DIRECTORY_DOWNLOADS)
        return File(appDir, filePath)
    }

    private fun contentExists(context: Context, uri: Uri): Boolean = try {
        // Membuka descriptor memastikan URI benar-benar menunjuk ke berkas yang
        // ada, bukan sekadar baris MediaStore/FileProvider yang tertinggal.
        context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
    } catch (_: FileNotFoundException) {
        false
    } catch (_: Exception) {
        // Tidak bisa memastikan (mis. izin ditolak sementara): jangan hapus.
        true
    }
}
