package com.ehan.downloaders.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {

    @Query(
        "SELECT * FROM downloadData ORDER BY id ASC"
    )
    fun getAllDownloadData(): Flow<List<DownloadData>>

    @Insert
    suspend fun insertDownloadData(
        dataUrai: DownloadData
    )

    @Query("DELETE FROM downloadData WHERE id IN (:messageIds)")
    suspend fun deleteDownloadDataByIds(
        messageIds: List<Long>
    )
    @Query("DELETE FROM downloadData WHERE timestamp IN (:timestamps)")
    suspend fun deleteDownloadDataByTimestamp(
        timestamps: List<Long>
    )

    @Query("DELETE FROM downloadData")
    suspend fun deleteAllDownloadData()
}
