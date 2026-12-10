package com.ehan.downloaders.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val filePath: String,
    val thumbnailUrl: String? = null,
    val fileSizeFormatted: String? = null,
    val type: String, // "video" / "image" / "audio"
    val source: String, // "tiktok", dst.
    val sourceUrl: String, // "tiktok", dst.
    val timestamp: Long = System.currentTimeMillis()
)

/**
@Entity(
    tableName = "downloadData",
    indices = [Index(value = ["url"], unique = true)]
)
data class DownloadData(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val url: String,

    @Embedded(prefix = "urai_")
    val dataUrai: UraiDataModel,

    val timestamp: Long = System.currentTimeMillis(),

    val payloadJson: String? = null
)
*/