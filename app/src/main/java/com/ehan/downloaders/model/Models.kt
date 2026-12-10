package com.ehan.downloaders.model

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import kotlinx.serialization.Serializable

data class ProviderInfo(
    val id: String,
    val name: String,
    val color: Long,
    val domains: List<String>,
    val enabled: Boolean,
)

data class Author(
    val name: String = "Tidak diketahui",
    val username: String = "",
    val avatar: String = "",
)

data class Stats(
    val views: Long = 0,
    val likes: Long = 0,
    val comments: Long = 0,
    val shares: Long = 0,
)

enum class DownloadType { VIDEO, AUDIO, IMAGE }

data class DownloadOption(
    val platform: String,
    val label: String,
    val sublabel: String = "",
    val url: String,
    val sourceUrl: String,
    val filename: String,
    val type: DownloadType = DownloadType.VIDEO,
    val accent: Boolean = false,
)

/** Bentuk hasil sama seperti objek yang dikembalikan providers.js. */
data class MediaResult(
    val platform: String,
    val title: String,
    val author: Author,
    val thumbnail: String,
    val duration: Long = 0,
    val stats: Stats = Stats(),
    val sourceUrl: String,
    val downloads: List<DownloadOption>,
)

@Serializable
data class HistoryItem(
    val title: String,
    val thumbnail: String,
    val platform: String,
    val platformName: String,
    val sourceUrl: String,
    val time: Long,
)

@Serializable
data class GaleryItem(
    val title: String,
    val thumbnail: String,
    val platform: String,
    val platformName: String,
    val sourceUrl: String,
    val time: Long,
)

sealed interface HomeUiState {
    data object Idle : HomeUiState
    data class Loading(val message: String, val provider: ProviderInfo? = null) : HomeUiState
    data class Success(val result: MediaResult) : HomeUiState
    data class Error(val provider: ProviderInfo, val message: String) : HomeUiState
}

sealed class DurationToast {
    data class Millis(val value: Long = 4000L) : DurationToast()
    data class Snackbar(val value: SnackbarDuration = SnackbarDuration.Short) : DurationToast()
}

enum class ToastType { INFO, SUCCESS, ERROR }

data class UiEvent(
    val message: String,
    val type: ToastType = ToastType.INFO,
    val duration: DurationToast = DurationToast.Millis(3000L),
    val withDismissAction: Boolean = false,
)

