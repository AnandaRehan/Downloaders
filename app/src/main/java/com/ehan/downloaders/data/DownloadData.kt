package com.ehan.downloaders.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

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