package com.ehan.downloaders

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.ehan.downloaders.data.AppRuntimeSettings
import com.ehan.downloaders.data.UserPreferencesRepository
import com.ehan.downloaders.download.DownloadEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Ekstensi DataStore Preferences pada Context
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Custom Application class yang didaftarkan di AndroidManifest.xml:
 * <application
 *     android:name=".Application"
 *     ... >
 */
class Downloaders : Application() {

    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        instance = this
        userPreferencesRepository = UserPreferencesRepository(dataStore)

        // Terapkan pengaturan yang dibutuhkan lapisan non-UI (API key & batas
        // unduhan serentak) setiap kali DataStore berubah.
        applicationScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { preferences ->
                AppRuntimeSettings.apply(preferences)
                DownloadEngine.setMaxConcurrent(preferences.maxConcurrentDownloads)
            }
        }
    }

    companion object {
        lateinit var instance: Downloaders
            private set
    }
}
