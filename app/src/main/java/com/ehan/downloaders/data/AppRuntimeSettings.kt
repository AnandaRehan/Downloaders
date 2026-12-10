package com.ehan.downloaders.data

import com.ehan.downloaders.AppConfig

/**
 * Salinan pengaturan yang perlu dibaca tanpa suspend dari lapisan jaringan
 * (misalnya [TiktokRepository] dan floating downloader).
 *
 * Nilai aslinya tetap disimpan di DataStore. [UserPreferencesRepository]
 * memperbarui cache ini saat pengguna menyimpan perubahan, dan
 * [com.ehan.downloaders.Downloaders] menyinkronkannya sekali lagi saat aplikasi
 * dimulai agar nilai bertahan setelah proses ditutup.
 */
object AppRuntimeSettings {

    @Volatile
    private var customTikwmApiKey: String = ""

    /** Kunci custom bila ada; jika tidak, pakai kunci bawaan APK. */
    val tikwmApiKey: String
        get() = customTikwmApiKey.ifBlank { AppConfig.TIKTOK_API_KEY }

    val hasCustomTikwmApiKey: Boolean
        get() = customTikwmApiKey.isNotBlank()

    fun setCustomTikwmApiKey(value: String) {
        customTikwmApiKey = value.trim()
    }

    fun apply(preferences: UserPreferences) {
        setCustomTikwmApiKey(preferences.tiktokApiKey)
    }
}
