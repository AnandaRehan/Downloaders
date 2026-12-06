package com.ehan.downloaders.ui

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ehan.downloaders.Downloaders
import com.ehan.downloaders.data.HistoryStore
import com.ehan.downloaders.data.UserPreferences
import com.ehan.downloaders.data.UserPreferencesRepository
import com.ehan.downloaders.data.Providers
import com.ehan.downloaders.data.TiktokRepository
// import com.ehan.downloaders.ui.Destinations
import com.ehan.downloaders.ui.theme.ThemeMode
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.DownloadType
import com.ehan.downloaders.model.HomeUiState
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.DurationToast
import com.ehan.downloaders.model.HistoryItem
import com.ehan.downloaders.model.UiEvent
import com.ehan.downloaders.util.Format
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class UiNotification(
    val id: Long = System.currentTimeMillis(),
    val message: String
)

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

    var url: String by androidx.compose.runtime.mutableStateOf("")
        private set

    var uiState: HomeUiState by androidx.compose.runtime.mutableStateOf(HomeUiState.Idle)
        private set

    val busy: Boolean get() = uiState is HomeUiState.Loading

    private val _statusMessage = MutableStateFlow<UiNotification?>(null)
    val statusMessage: StateFlow<UiNotification?> = _statusMessage.asStateFlow()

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
        if (uiState is HomeUiState.Loading) return
        uiState = HomeUiState.Loading(
            message = "Menganalisa...",
        )
        viewModelScope.launch {
            delay(200)
            val value = url.trim() // : String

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

    /** Unduhan memakai DownloadManager sistem (folder Downloads). */
    fun download(context: Context, option: DownloadOption) {
        val mediaUrl = Format.safeUrl(option.url)
        if (mediaUrl == null) {
            notify(UiEvent(message = "Tautan unduhan ini tidak tersedia.", type=ToastType.ERROR))
            return
        }

        val appContext = context.applicationContext
        val title = (uiState as? HomeUiState.Success)?.result?.title.orEmpty()

        try {
            val request = DownloadManager.Request(Uri.parse(mediaUrl))
                .setTitle(listOfNotNull(option.label, title.ifBlank { null }).joinToString(" · "))
                .setDescription(option.sublabel.ifBlank { "Downloaders" })
                .setMimeType(
                    when (option.type) {
                        DownloadType.AUDIO -> "audio/mpeg"
                        DownloadType.IMAGE -> "image/jpeg"
                        DownloadType.VIDEO -> "video/mp4"
                    }
                )
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    option.filename,
                )
            } else {
                // Tidak butuh izin WRITE_EXTERNAL_STORAGE untuk direktori aplikasi.
                request.setDestinationInExternalFilesDir(
                    appContext,
                    Environment.DIRECTORY_DOWNLOADS,
                    option.filename,
                )
            }

            val manager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            notify(UiEvent(message="Unduhan dimulai. Cek folder Downloads / notifikasi.", type=ToastType.SUCCESS))
        } catch (e: Exception) {
            notify(UiEvent(message="Gagal memulai unduhan: ${e.message ?: "coba lagi"}", type =ToastType.ERROR))
        }
    }

    fun setUsername(newUsername: String) {
        val trimmed = newUsername.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch {
                repository.updateUsername(trimmed)
                _statusMessage.value = UiNotification(message = "Nama berhasil disimpan ke DataStore!")
            }
        }
    }

    fun setThemeMode(theme: String) {
        viewModelScope.launch {
            repository.setThemeMode(theme)
            _statusMessage.value = UiNotification(message = "Theme Mode Diubah ke $theme!")
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            _statusMessage.value = UiNotification(
                message = if (enabled) "Notifikasi diaktifkan" else "Notifikasi dimatikan"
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
        viewModelScope.launch {
            repository.clearAll()
            _statusMessage.value = UiNotification(message = "DataStore Preferences telah di-reset ke nilai awal")
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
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