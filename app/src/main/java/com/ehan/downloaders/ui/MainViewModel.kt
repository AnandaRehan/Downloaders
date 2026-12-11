package com.ehan.downloaders.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.Downloaders
import com.ehan.downloaders.data.AppRuntimeSettings
import com.ehan.downloaders.data.HistoryStore
import com.ehan.downloaders.data.UserPreferences
import com.ehan.downloaders.data.UserPreferencesRepository
import com.ehan.downloaders.data.Providers
import com.ehan.downloaders.data.TiktokRepository
import com.ehan.downloaders.data.TikwmAccountInfo
import com.ehan.downloaders.download.DownloadEngine
import com.ehan.downloaders.download.InAppDownloadRequest
// import com.ehan.downloaders.ui.Destinations
import com.ehan.downloaders.ui.theme.ThemeMode
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.DownloadType
import com.ehan.downloaders.model.HomeUiState
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.DurationToast
import com.ehan.downloaders.model.HistoryItem
import com.ehan.downloaders.model.UiEvent
import com.ehan.downloaders.util.DownloadFolder
import com.ehan.downloaders.util.Format
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface ApiKeyTestState {
    data object Idle : ApiKeyTestState
    data object Loading : ApiKeyTestState
    data class Success(val account: TikwmAccountInfo) : ApiKeyTestState
    data class Error(val message: String) : ApiKeyTestState
}

class MainViewModel(
    application: Application,
    private val repository: UserPreferencesRepository = 
        (application as? Downloaders)?.userPreferencesRepository 
        ?: throw IllegalStateException("Application is not an instance of Downloaders")
) : AndroidViewModel(application) {

    // Mengambil preferences secara reaktif dari DataStore melalui Flow
    val userPreferences: StateFlow<UserPreferences> = repository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    private val historyStore = HistoryStore(application.applicationContext)

    val history = historyStore.items.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    /** Progres unduhan internal aplikasi, dipakai tab Unduhan + banner. */
    val downloads = DownloadEngine.downloads

    var url: String by androidx.compose.runtime.mutableStateOf("")
        private set

    var uiState: HomeUiState by androidx.compose.runtime.mutableStateOf(HomeUiState.Idle)
        private set

    val busy: Boolean get() = uiState is HomeUiState.Loading

    private val _apiKeyTestState = MutableStateFlow<ApiKeyTestState>(ApiKeyTestState.Idle)
    val apiKeyTestState: StateFlow<ApiKeyTestState> = _apiKeyTestState.asStateFlow()
    private var apiKeyTestJob: Job? = null

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

     // Menggunakan SharedFlow untuk event navigasi sekali jalan (one-time event)
    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    val enabledAnalisa: Boolean get() = url.isNotBlank() || uiState !is HomeUiState.Loading


    fun seedUrl(value: String) {
        if (value.isNotBlank()) url = value.trim()
    }

    fun onUrlChange(value: String) {
        url = value
    }

    fun clearUrl() {
        url = ""
        uiState = HomeUiState.Idle
    }

    fun notify(uiEvent: UiEvent) {
        _events.tryEmit(uiEvent)
    }

    fun submit() {
        val value = url.trim() // : String
        if (uiState is HomeUiState.Loading) return
        if (value.isNotBlank()) {
            uiState = HomeUiState.Loading(
                message = "Menganalisa...",
            )
        }
        viewModelScope.launch {
            delay(200)
            if (value.isBlank()) {
                notify(UiEvent(message = "Tempel link dulu ya.", type = ToastType.ERROR))
                uiState = HomeUiState.Idle
                return@launch
            }

            val test = when {
                value.lowercase() == "tiktok" -> "tiktok"
                else -> null
            } // : String?

            if (!Format.isWebUrl(value) && test == null) {
                notify(UiEvent(message = "Link tidak valid. Periksa kembali.", type = ToastType.ERROR))
                uiState = HomeUiState.Idle
                return@launch
            }

            uiState = HomeUiState.Loading(
                message = "Memproses Link...",
            )

            delay(200)
            val provider = if (test != null) { Providers.get(test) } else { Providers.detect(value) }
            if (provider == null) {
                if (test  != null) {
                    notify(UiEvent(message = "Link tidak valid. Periksa kembali.", type = ToastType.ERROR))
                    uiState = HomeUiState.Idle
                    return@launch
                } else {
                    notify(UiEvent(message = "Platform belum didukung. Saat ini.", type = ToastType.ERROR))
                    uiState = HomeUiState.Idle
                    return@launch
                }
            }
            if (!provider.enabled && test == null) {
                notify(UiEvent(message ="${provider.name} segera hadir.",type = ToastType.INFO))
                uiState = HomeUiState.Idle
                return@launch
            }
            uiState = HomeUiState.Loading(
                message = "Mengambil media dari ${provider.name}…",
                provider = provider
            )
            launch {
                runCatching {
                    when (provider.id) {
                        "tiktok" -> {
                            if (test != null) {
                                val hasil = TiktokRepository.getTest()
                                if (hasil != null) {
                                    hasil
                                } else {
                                    throw Exception()
                                }
                            } else {
                                TiktokRepository.resolve(value)
                            }
                        }
                        else -> throw Exception("Platform belum didukung. Saat ini.")
                    }
                }
                .onSuccess { result ->
                    uiState = HomeUiState.Success(result)
                    historyStore.add(result)
                    notify(UiEvent(message ="Media berhasil diambil.", type =ToastType.SUCCESS))
                }
                .onFailure { error ->
                    uiState = HomeUiState.Error(
                        provider = provider,
                        message = error.message ?: "Terjadi kesalahan yang tidak diketahui.",
                    )
                    notify(UiEvent(message ="Gagal mengambil media. Lihat detail di kartu hasil.", type = ToastType.ERROR))
                }
            }
        }
    }

    fun retry() = submit()

    // Fungsi yang dipanggil ketika ViewModel ingin memindahkan halaman
    fun triggerTabNavigation(route: String) {
        viewModelScope.launch {
            _navigationEvent.emit(route)
        }
    }

    fun openFromHistory(item: HistoryItem) {
        if (item.sourceUrl == url) {
            triggerTabNavigation(Destinations.HOME)
        } else {
            url = item.sourceUrl
            uiState = HomeUiState.Idle
            triggerTabNavigation(Destinations.HOME)
            notify(UiEvent(message = "Link dimuat dari riwayat. Klik Download.", type = ToastType.INFO))
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyStore.clear()
            notify(UiEvent(message = "Riwayat dihapus.", type = ToastType.SUCCESS))
        }
    }

    /** Unduhan dikelola sendiri oleh aplikasi, progres tampil di tab Unduhan. */
    fun download(context: Context, option: DownloadOption) {
        val mediaUrl = Format.safeUrl(option.url)
        if (mediaUrl == null) {
            notify(UiEvent(message = "Tautan unduhan ini tidak tersedia.", type=ToastType.ERROR))
            return
        }

        val appContext = context.applicationContext
        val result = (uiState as? HomeUiState.Success)?.result
        val title = listOfNotNull(
            option.platform.takeIf { it.isNotBlank() },
            option.label.takeIf { it.isNotBlank() },
            result?.title?.takeIf { it.isNotBlank() } ?: "TikTok ${System.currentTimeMillis().toString()}",
        ).joinToString(" · ").ifBlank { "Media" }

        val request = InAppDownloadRequest(
            url = mediaUrl,
            fileName = option.filename,
            title = title,
            mimeType = when (option.type) {
                DownloadType.AUDIO -> "audio/mpeg"
                DownloadType.IMAGE -> "image/jpeg"
                DownloadType.VIDEO -> "video/mp4"
            },
            mediaType = option.type.name,
            source = result?.platform ?: "downloaders",
            thumbnailUrl = result?.thumbnail,
            sourceUrl = option.sourceUrl,
        )

        DownloadEngine.enqueue(appContext, listOf(request))
        notify(
            UiEvent(
                message = "Unduhan dimulai. Buka tab Unduhan untuk melihat progres.",
                type = ToastType.SUCCESS,
            ),
        )
    }

    fun cancelDownload(id: String) = DownloadEngine.cancel(id)

    fun cancelAllDownloads() = DownloadEngine.cancelAll()

    fun retryDownload(context: Context, id: String): Boolean =
        DownloadEngine.retry(context.applicationContext, id)

    fun openDownload(context: Context, id: String): String? =
        DownloadEngine.open(context.applicationContext, id)

    fun removeDownload(id: String) = DownloadEngine.remove(id)

    fun clearFinishedDownloads() = DownloadEngine.clearFinished()

    fun setUsername(newUsername: String) {
        val trimmed = newUsername.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch {
                repository.updateUsername(trimmed)
                notify(
                    UiEvent(
                        message = "Nama pengguna disimpan.",
                        type = ToastType.SUCCESS,
                    ),
                )
            }
        }
    }

    fun setThemeMode(theme: String) {
        val label = when (theme) {
            ThemeMode.LIGHT.label -> "Terang"
            ThemeMode.DARK.label -> "Gelap"
            else -> "Sistem"
        }
        viewModelScope.launch {
            repository.setThemeMode(theme)
            notify(
                UiEvent(
                    message = "Tema diubah ke $label.",
                    type = ToastType.SUCCESS,
                ),
            )
        }
    }

    fun setMaxConcurrentDownloads(value: Int) {
        val normalized = value.coerceIn(
            AppConfig.MIN_CONCURRENT_DOWNLOADS,
            AppConfig.MAX_CONCURRENT_DOWNLOADS,
        )
        DownloadEngine.setMaxConcurrent(normalized)
        viewModelScope.launch {
            repository.setMaxConcurrentDownloads(normalized)
        }
    }

    fun setDownloadSubfolder(value: String) {
        val normalized = DownloadFolder.normalize(value)
        viewModelScope.launch {
            repository.setDownloadSubfolder(normalized)
            notify(
                UiEvent(
                    message = "Folder unduhan diubah ke Downloads/$normalized.",
                    type = ToastType.SUCCESS,
                ),
            )
        }
    }

    fun setTiktokApiKey(value: String) {
        val normalized = value.trim()
        clearApiKeyTestState()
        viewModelScope.launch {
            repository.setTiktokApiKey(normalized)
            val message = when {
                normalized.isNotEmpty() -> "Kunci API custom disimpan."
                AppConfig.HAS_BUILT_IN_TIKTOK_API_KEY ->
                    "Kunci custom dihapus. Aplikasi memakai kunci bawaan."
                else -> "Kunci API dihapus. Tambahkan kunci agar TikTok bisa diproses."
            }
            notify(UiEvent(message = message, type = ToastType.SUCCESS))
        }
    }

    fun clearTiktokApiKey() = setTiktokApiKey("")

    /**
     * Uji kunci yang sedang diketik. Kolom kosong berarti menguji kunci
     * bawaan APK (jika tersedia).
     */
    fun testTikwmApiKey(rawKey: String? = null) {
        apiKeyTestJob?.cancel()
        apiKeyTestJob = null

        val candidate = rawKey?.trim().orEmpty().ifBlank { AppConfig.TIKTOK_API_KEY }
        if (candidate.isBlank()) {
            _apiKeyTestState.value = ApiKeyTestState.Error(
                "Isi kunci API terlebih dahulu, lalu tekan Uji.",
            )
            return
        }

        _apiKeyTestState.value = ApiKeyTestState.Loading
        apiKeyTestJob = viewModelScope.launch {
            try {
                val account = TiktokRepository.verifyApiKey(candidate)
                _apiKeyTestState.value = ApiKeyTestState.Success(account)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _apiKeyTestState.value = ApiKeyTestState.Error(
                    e.message?.takeIf { it.isNotBlank() } ?: "Gagal menguji kunci API.",
                )
            }
        }
    }

    fun clearApiKeyTestState() {
        apiKeyTestJob?.cancel()
        apiKeyTestJob = null
        _apiKeyTestState.value = ApiKeyTestState.Idle
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            notify(
                UiEvent(
                    message = if (enabled) "Notifikasi diaktifkan." else "Notifikasi dimatikan.",
                    type = ToastType.SUCCESS,
                ),
            )
        }
    }

    fun incrementCounter() {
        viewModelScope.launch {
            repository.incrementCounter()
        }
    }
    fun decrementCounter() {
        viewModelScope.launch {
            repository.decrementCounter()
        }
    }
    fun resetCounter() {
        viewModelScope.launch {
            repository.resetCounter()
        }
    }

    fun setFloatingRunning(value: Boolean) {
        viewModelScope.launch {
            repository.setFloatingRunning(value)
        }
    }

    fun floatingRunningOff() {
        setFloatingRunning(false)
    }

    fun floatingRunningOn() {
        setFloatingRunning(true)
    }

    fun resetToDefaults() {
        DownloadEngine.setMaxConcurrent(AppConfig.DEFAULT_CONCURRENT_DOWNLOADS)
        AppRuntimeSettings.setDownloadSubfolder(DownloadFolder.DEFAULT)
        clearApiKeyTestState()
        viewModelScope.launch {
            repository.clearAll()
            notify(
                UiEvent(
                    message = "Semua pengaturan dikembalikan ke awal.",
                    type = ToastType.SUCCESS,
                ),
            )
        }
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    // Ambil repository secara aman dari custom Application
                    val app = application as? Downloaders 
                        ?: throw IllegalStateException("Application must be an instance of Downloaders")
                    return MainViewModel(application, app.userPreferencesRepository) as T
                }
            }
    }
}