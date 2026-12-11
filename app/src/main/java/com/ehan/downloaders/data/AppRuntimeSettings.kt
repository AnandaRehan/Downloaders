package com.ehan.downloaders.data

import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.util.DownloadFolder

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

    @Volatile
    private var storageFolder: String = DownloadFolder.DEFAULT

    /** Kunci custom bila ada; jika tidak, pakai kunci bawaan APK. */
    val tikwmApiKey: String
        get() = customTikwmApiKey.ifBlank { AppConfig.TIKTOK_API_KEY }

    val hasCustomTikwmApiKey: Boolean
        get() = customTikwmApiKey.isNotBlank()

    /** Subfolder unduhan aktif, relatif terhadap folder Download sistem. */
    val downloadSubfolder: String
        get() = storageFolder

    fun setCustomTikwmApiKey(value: String) {
        customTikwmApiKey = value.trim()
    }

    fun setDownloadSubfolder(value: String) {
        storageFolder = DownloadFolder.normalize(value)
    }

    fun apply(preferences: UserPreferences) {
        setCustomTikwmApiKey(preferences.tiktokApiKey)
        setDownloadSubfolder(preferences.downloadSubfolder)
    }
}
