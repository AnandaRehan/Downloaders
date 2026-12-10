package com.ehan.downloaders.util

import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale

object Format {

    /** Versi ringkas ala Intl.NumberFormat("id-ID", { notation: "compact" }). */
    fun compact(value: Number?): String {
        val number = value?.toDouble() ?: 0.0
        if (!number.isFinite() || number <= 0) return "0"

        fun trim(v: Double): String {
            val rounded = kotlin.math.round(v * 10) / 10
            return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
        }

        return when {
            number >= 1_000_000 -> "${trim(number / 1_000_000)}jt"
            number >= 1_000 -> "${trim(number / 1_000)}rb"
            else -> number.toLong().toString()
        }
    }

    /** Detik -> m:ss, sama seperti formatDuration() di script.js. */
    fun duration(seconds: Number?): String {
        val total = seconds?.toDouble()?.let { if (it.isFinite()) kotlin.math.round(it).toLong() else 0L } ?: 0L
        if (total <= 0) return ""
        val minutes = total / 60
        val rest = total % 60
        return "$minutes:${rest.toString().padStart(2, '0')}"
    }

    fun timeAgo(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        if (diff < 60_000) return "baru saja"

        val minutes = diff / 60_000
        if (minutes < 60) return "$minutes menit lalu"

        val hours = minutes / 60
        if (hours < 24) return "$hours jam lalu"

        val days = hours / 24
        if (days < 30) return "$days hari lalu"
    
        return SimpleDateFormat(
            "d MMM",
            Locale
              .Builder()
              .setLanguage("id")
              .setRegion("ID")
              .build()
        ).format(timestamp)
    }

    /** Hanya izinkan http/https, sama seperti safeUrl() di script.js. */
    fun safeUrl(raw: String?): String? = try {
        val uri = URI.create(raw?.trim() ?: "")
        if (uri.scheme?.lowercase(Locale.ROOT) in setOf("http", "https") && uri.host != null) uri.toString() else null
    } catch (e: Exception) {
        null
    }

    fun isWebUrl(raw: String): Boolean = safeUrl(raw) != null

    /** Dipertahankan untuk kompatibilitas; logika ada di [FileName.sanitizePart]. */
    fun sanitizeFilename(value: String?): String = FileName.sanitizePart(value, "tiktok")

    /** 1.2 MB, 850 KB, dst. */
    fun fileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var unit = 0
        while (value >= 1024.0 && unit < units.lastIndex) {
            value /= 1024.0
            unit++
        }
        return if (unit == 0) {
            "${value.toLong()} ${units[unit]}"
        } else {
            String.format(Locale.US, "%.1f %s", value, units[unit])
        }
    }

    fun speed(bytesPerSecond: Long): String {
        if (bytesPerSecond <= 0L) return "0 B/s"
        return "${fileSize(bytesPerSecond)}/s"
    }
}