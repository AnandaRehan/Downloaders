package com.ehan.downloaders.util

import java.util.Locale

/**
 * Satu sumber kebenaran untuk semua nama berkas hasil unduhan.
 *
 * Semua platform dan jalur unduhan (UI, floating bubble, mesin unduhan) harus
 * memakai [build] agar format nama tetap konsisten. [cleanFileName] dan
 * [withExtension] dipakai sebagai pengaman terakhir di [DownloadEngine].
 */
object FileName {

    const val MAX_LENGTH = 120
    private const val MAX_PART_LENGTH = 48

    private val ILLEGAL_CHARS = Regex("""[\\/:*?"<>|\n\r\t]+""")
    private val MULTIPLE_UNDERSCORES = Regex("_+")
    private val KNOWN_EXTENSIONS = setOf(
        "mp4", "mp3", "m4a", "aac", "opus", "wav", "webm", "mov",
        "jpg", "jpeg", "png", "webp", "gif", "bin",
    )

    /**
     * Bersihkan satu komponen nama (platform, penulis, id, atau varian).
     * Karakter di luar huruf/angka/titik/strip diganti dengan garis bawah.
     */
    fun sanitizePart(value: String?, fallback: String = "media"): String {
        val cleaned = (value ?: "")
            .replace(Regex("[^\\w.-]+"), "_")
            .replace(MULTIPLE_UNDERSCORES, "_")
            .trim('_', '.', '-', ' ')
            .take(MAX_PART_LENGTH)
            .trim('_', '.', '-', ' ')

        return cleaned.ifBlank { fallback.trim() }
    }

    /**
     * Bentuk nama berkas dari komponen-komponennya.
     *
     * Contoh: `build("tiktok", "user", "123", "hd", "mp4")`
     * menghasilkan `123-tiktok-user-hd.mp4`.
     */
    fun build(
        platform: String,
        author: String? = null,
        title: String? = null,
        variant: String? = null,
        extension: String,
    ): String {
        val parts = listOfNotNull(
            sanitizePart(if (title != null) { title.take(40) } else { title }, "(Downloaders)").takeIf { it.isNotBlank() },
            sanitizePart(platform, "media").takeIf { it.isNotBlank() },
            sanitizePart(author, "").takeIf { it.isNotBlank() },
            sanitizePart(variant, "").takeIf { it.isNotBlank() },
        )

        val base = cleanFileName(parts.joinToString("-"), "media")
        return withExtension(base, extension)
    }

    /**
     * Bersihkan nama berkas lengkap dari luar [build] (misalnya nama dari
     * server). Spasi tetap dipertahankan, karakter terlarang diganti `_`.
     */
    fun cleanFileName(value: String?, fallback: String = "downloaders"): String {
        val cleaned = (value ?: "")
            .replace(ILLEGAL_CHARS, "_")
            .replace(MULTIPLE_UNDERSCORES, "_")
            .trim()
            .take(MAX_LENGTH)
            .trim(' ', '_', '.', '-')

        return cleaned.ifBlank { "$fallback-${System.currentTimeMillis()}" }
    }

    /** Tambahkan ekstensi hanya jika nama belum punya ekstensi media yang dikenal. */
    fun withExtension(fileName: String, extension: String): String {
        val safeExtension = extension.trim().removePrefix(".").lowercase(Locale.ROOT)
        if (safeExtension.isBlank()) return fileName

        val currentExtension = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return if (currentExtension in KNOWN_EXTENSIONS) fileName else "$fileName.$safeExtension"
    }

    /** Ekstensi cadangan berdasarkan MIME dari respons server. */
    fun extensionForMime(mime: String): String = when {
        mime.startsWith("video/") -> "mp4"
        mime.startsWith("audio/") -> "mp3"
        mime.startsWith("image/") -> "jpg"
        else -> "bin"
    }
}
