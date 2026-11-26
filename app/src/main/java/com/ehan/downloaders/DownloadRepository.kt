package com.ehan.downloaders

import com.ehan.downloaders.data.DownloadDao
import com.ehan.downloaders.data.DownloadData
import com.ehan.downloaders.data.UraiDataModel
import kotlinx.coroutines.delay

class DownloadRepository(
    private val downloadDao: DownloadDao
) {
    fun getMessages() =
        downloadDao.getAllDownloadData()

    suspend fun saveDownloadData(
        downloadData: DownloadData
    ) {
        downloadDao.insertDownloadData(
            downloadData
        )
    }

    suspend fun deleteMessages(messageIds: List<Long>) {
        if (messageIds.isNotEmpty()) {
            downloadDao.deleteDownloadDataByIds(messageIds)
        }
    }

    suspend fun clearMessages() {
        downloadDao.deleteAllDownloadData()
    }

}