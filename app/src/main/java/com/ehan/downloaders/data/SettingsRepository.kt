package com.ehan.downloaders.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.ui.theme.ThemeMode
import com.ehan.downloaders.util.DownloadFolder

data class UserPreferences(
    val username: String = "Pengguna Android",
    val isDarkTheme: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val counter: Int = 0,
    val themeMode: String = ThemeMode.SYSTEM.label,
    val isFloatingRunning: Boolean = false,
    val maxConcurrentDownloads: Int = AppConfig.DEFAULT_CONCURRENT_DOWNLOADS,
    /** Kunci custom dari dashboard TikWM. Kosong berarti memakai kunci bawaan APK. */
    val tiktokApiKey: String = "",
    /** Subfolder relatif di dalam Downloads, mis. `Downloaders` atau `Downloaders/TikTok`. */
    val downloadSubfolder: String = DownloadFolder.DEFAULT,
)

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val USERNAME = stringPreferencesKey("username")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val COUNTER = intPreferencesKey("counter")
        val THEMEMODE = stringPreferencesKey("theme_mode")
        val FLOATINGRUNNING = booleanPreferencesKey("floating_running")
        val MAX_CONCURRENT_DOWNLOADS = intPreferencesKey("max_concurrent_downloads")
        val TIKTOK_API_KEY = stringPreferencesKey("tiktok_api_key")
        val DOWNLOAD_SUBFOLDER = stringPreferencesKey("download_subfolder")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val username: String = preferences[PreferencesKeys.USERNAME] ?: "Pengguna Android"
            val isDarkTheme: Boolean = preferences[PreferencesKeys.DARK_THEME] ?: false
            val notificationsEnabled: Boolean = preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true
            val counter: Int = preferences[PreferencesKeys.COUNTER] ?: 0
            val themeMode: String = preferences[PreferencesKeys.THEMEMODE] ?: (ThemeMode.SYSTEM).label
            val isFloatingRunning: Boolean = preferences[PreferencesKeys.FLOATINGRUNNING] ?: false
            val maxConcurrentDownloads: Int = (preferences[PreferencesKeys.MAX_CONCURRENT_DOWNLOADS]
                ?: AppConfig.DEFAULT_CONCURRENT_DOWNLOADS).coerceIn(
                AppConfig.MIN_CONCURRENT_DOWNLOADS,
                AppConfig.MAX_CONCURRENT_DOWNLOADS,
            )
            val tiktokApiKey: String = preferences[PreferencesKeys.TIKTOK_API_KEY].orEmpty()
            val downloadSubfolder: String = DownloadFolder.normalize(
                preferences[PreferencesKeys.DOWNLOAD_SUBFOLDER],
            )
            UserPreferences(
                username = username,
                isDarkTheme = isDarkTheme,
                notificationsEnabled = notificationsEnabled,
                counter = counter,
                themeMode = themeMode,
                isFloatingRunning = isFloatingRunning,
                maxConcurrentDownloads = maxConcurrentDownloads,
                tiktokApiKey = tiktokApiKey,
                downloadSubfolder = downloadSubfolder,
            )
        }

    suspend fun updateUsername(username: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USERNAME] = username
        }
    }

    suspend fun setThemeMode(_theme: String) {
        var theme: String = when (_theme) {
            ThemeMode.LIGHT.label -> {
                ThemeMode.LIGHT.label
            }
            ThemeMode.DARK.label -> {
                ThemeMode.DARK.label
            }
            else -> {
                ThemeMode.SYSTEM.label
            }
        }
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEMEMODE] = theme
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setMaxConcurrentDownloads(value: Int) {
        val normalized = value.coerceIn(
            AppConfig.MIN_CONCURRENT_DOWNLOADS,
            AppConfig.MAX_CONCURRENT_DOWNLOADS,
        )
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.MAX_CONCURRENT_DOWNLOADS] = normalized
        }
    }

    suspend fun setTiktokApiKey(value: String) {
        val normalized = value.trim()
        AppRuntimeSettings.setCustomTikwmApiKey(normalized)
        dataStore.edit { preferences ->
            if (normalized.isEmpty()) {
                preferences.remove(PreferencesKeys.TIKTOK_API_KEY)
            } else {
                preferences[PreferencesKeys.TIKTOK_API_KEY] = normalized
            }
        }
    }

    suspend fun clearTiktokApiKey() = setTiktokApiKey("")

    suspend fun setDownloadSubfolder(value: String) {
        val normalized = DownloadFolder.normalize(value)
        AppRuntimeSettings.setDownloadSubfolder(normalized)
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DOWNLOAD_SUBFOLDER] = normalized
        }
    }

    private suspend fun setCounter(angka: Int, tipe: String = "set") {
        dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.COUNTER] ?: 0
            when (tipe) {
                "+" -> {
                    preferences[PreferencesKeys.COUNTER] = current + angka
                }
                "-" -> {
                    preferences[PreferencesKeys.COUNTER] = current - angka
                }
                else -> {
                    preferences[PreferencesKeys.COUNTER] = angka
                }
            }
        }
    }

    suspend fun setFloatingRunning(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.FLOATINGRUNNING] = value
        }
    }

    suspend fun incrementCounter() {
        setCounter(1, "+")
    }

    suspend fun decrementCounter() {
        setCounter(1, "-")
    }

    suspend fun resetCounter() {
        setCounter(0)
    }

    suspend fun clearAll() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
        AppRuntimeSettings.setCustomTikwmApiKey("")
        AppRuntimeSettings.setDownloadSubfolder(DownloadFolder.DEFAULT)
    }
}