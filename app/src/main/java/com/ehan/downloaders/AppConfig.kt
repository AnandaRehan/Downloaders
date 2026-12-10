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
    val ISDEBUG: Boolean = BuildConfig.BUILD_TYPE.contains("debug", ignoreCase = true) || BuildConfig.DEBUG
    // Bukan `const val`: BuildConfig.TIKWM_API_KEY bukan konstanta waktu kompilasi Kotlin.
    val TIKTOK_API_KEY: String = buildConfigTikwmApiKey
        .takeIf { it.isNotBlank() && it != "YOUR_TIKWM_API_KEY" && it != "null" }
        .orEmpty()

    /** True bila APK dibangun dengan API key bawaan dari Gradle/local.properties. */
    val HAS_BUILT_IN_TIKTOK_API_KEY: Boolean get() = TIKTOK_API_KEY.isNotBlank()

    const val TIKTOK_ENDPOINT = "https://api.tikwmapi.com/"
    const val TIKTOK_DASHBOARD_INFO_ENDPOINT = "https://api.tikwmapi.com/dashboard_api/user/info"
    const val TIKTOK_KEYS_URL = "https://tikwmapi.com/dashboard/keys"
    const val REQUEST_TIMEOUT_MS = 30_000L

    /** Batas jumlah unduhan yang berjalan bersamaan. */
    const val MIN_CONCURRENT_DOWNLOADS = 1
    const val MAX_CONCURRENT_DOWNLOADS = 5
    const val DEFAULT_CONCURRENT_DOWNLOADS = 1
}
