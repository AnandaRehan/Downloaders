package com.ehan.downloaders

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ehan.downloaders.data.DownloadItem
import com.ehan.downloaders.data.GalleryDatabase
import com.ehan.downloaders.util.MediaFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GalleryViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = GalleryDatabase.get(app).downloadDao()
    private val appContext = app.applicationContext
    private val pruneMutex = Mutex()

    val items = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        pruneMissing()
    }

    fun add(item: DownloadItem) = viewModelScope.launch { dao.insert(item) }
    fun remove(item: DownloadItem) = viewModelScope.launch { dao.delete(item) }

    /**
     * Hapus entri galeri yang berkasnya sudah tidak ada di penyimpanan,
     * misalnya karena dihapus lewat aplikasi Galeri atau pengelola berkas.
     */
    fun pruneMissing() {
        viewModelScope.launch(Dispatchers.IO) {
            pruneMutex.withLock {
                val allItems = dao.getAll()
                if (allItems.isEmpty()) return@withLock

                val missingIds = allItems
                    .filterNot { MediaFiles.exists(appContext, it.filePath) }
                    .map { it.id }
                if (missingIds.isNotEmpty()) dao.deleteByIds(missingIds)
            }
        }
    }
}
