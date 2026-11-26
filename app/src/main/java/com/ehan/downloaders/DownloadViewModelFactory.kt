package com.ehan.downloaders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ehan.downloaders.data.DownloadDao

class DownloadViewModelFactory(
    private val downloadDao: DownloadDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(DownloadViewModel::class.java)) {

            return DownloadViewModel(
                downloadDao = downloadDao
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}