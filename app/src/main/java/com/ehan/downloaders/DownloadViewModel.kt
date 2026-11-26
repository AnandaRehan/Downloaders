package com.ehan.downloaders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ehan.downloaders.data.DownloadDao
import com.ehan.downloaders.data.DownloadData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class DownloadViewModel(
    downloadDao: DownloadDao
) : ViewModel() {

    private val repository =
        DownloadRepository(downloadDao)

    val dataDownloader: StateFlow<List<com.ehan.downloaders.data.DownloadData>> =
        repository.getMessages()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    var url: String by androidx.compose.runtime.mutableStateOf("")
        private set

    private val _currentDownload = MutableStateFlow<DownloadData?>(null)
    val currentDownload: StateFlow<DownloadData?> = _currentDownload.asStateFlow()

    private val _isRequest = MutableStateFlow<Boolean>(false)
    val isRequest: StateFlow<Boolean> = _isRequest.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage

    fun seedUrl(value: String) {
        if (value.isNotBlank()) url = value.trim()
    }

    fun onUrlChange(value: String) {
        url = value
    }

    fun clearUrl() {
        url = ""
      //  uiState = DownloadUiState.Idle
    }

    fun addDownloadData(downloadData: DownloadData, save: Boolean = true) {
        viewModelScope.launch {
            try {
                if (save) {
                    repository.saveDownloadData(downloadData)
                }
                _currentDownload.value = downloadData
            } catch (exception: Exception) {

                _errorMessage.value =
                    "Terjadi kesalahan saat memproses pesan."

            } finally {

            }
        }
    }

    fun currentDownloadChangeNull() {
        _currentDownload.value = null
    }

    fun loadingRequest(scope: CoroutineScope, callback: suspend () -> Unit) {
        _isRequest.value = true
        scope.launch {
            callback()
            _isRequest.value = false
        }
    }
}