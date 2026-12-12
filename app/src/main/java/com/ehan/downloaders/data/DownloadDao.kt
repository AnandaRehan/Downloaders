package com.ehan.downloaders.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<DownloadItem>>

    @Query("SELECT * FROM downloads WHERE type = :type ORDER BY timestamp DESC")
    fun observeByType(type: String): Flow<List<DownloadItem>>

    @Query("SELECT * FROM downloads")
    suspend fun getAll(): List<DownloadItem>

    @Insert
    suspend fun insert(item: DownloadItem): Long

    @Delete
    suspend fun delete(item: DownloadItem)

    @Query("DELETE FROM downloads WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
/**
@Dao
interface _DownloadDao {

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
*/
