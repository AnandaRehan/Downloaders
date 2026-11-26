package com.ehan.downloaders

/**
 * ============================================================
 *  KONFIGURASI MULTI DOWNLOADER (versi Android)
 * ============================================================
 *  API key dibaca dari BuildConfig yang dihasilkan Gradle
 *  (local.properties / environment variable / gradle property).
 *
 *  Catatan keamanan:
 *  nilai BuildConfig tetap bisa dibaca dari APK yang sudah di-build,
 *  jadi jangan pakai API key rahasia/berbayar untuk distribusi publik.
 *  Untuk produksi, pindahkan request ke backend proxy.
 * ============================================================
 */
private val buildConfigTikwmApiKey: String = BuildConfig.TIKWM_API_KEY.trim()

object AppConfig {
    // Bukan `const val`: BuildConfig.TIKWM_API_KEY bukan konstanta waktu kompilasi Kotlin.
    val TIKTOK_API_KEY: String = buildConfigTikwmApiKey
        .takeIf { it.isNotBlank() && it != "YOUR_TIKWM_API_KEY" && it != "null" }
        .orEmpty()

    const val TIKTOK_ENDPOINT = "https://api.tikwmapi.com/"
    const val REQUEST_TIMEOUT_MS = 60_000L
}
