package com.ehan.downloaders.download

import com.ehan.downloaders.util.DownloadFolder
import java.util.UUID

/** Status unduhan yang dikelola langsung oleh aplikasi (bukan DownloadManager sistem). */
enum class InAppDownloadStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    CANCELED,
}

/** Permintaan unduhan yang dikirim dari UI atau FloatingDownloadProcessor. */
data class InAppDownloadRequest(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val fileName: String,
    val title: String,
    val mimeType: String,
    /** VIDEO / IMAGE / AUDIO, dipakai juga untuk metadata Gallery. */
    val mediaType: String,
    val source: String,
    val thumbnailUrl: String? = null,
    val sourceUrl: String,
)

/** Satu item unduhan beserta progresnya. Dibagikan lewat StateFlow ke seluruh UI. */
data class InAppDownload(
    val id: String,
    val url: String,
    val fileName: String,
    val title: String,
    val mimeType: String,
    val mediaType: String,
    val source: String,
    val thumbnailUrl: String? = null,
    val sourceUrl: String,
    /** Subfolder yang dipakai saat item ini diantrekan. */
    val storageFolder: String = DownloadFolder.DEFAULT,
    val status: InAppDownloadStatus = InAppDownloadStatus.QUEUED,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val progress: Float = 0f,
    val savedUri: String? = null,
    val savedPath: String? = null,
    val error: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null,
) {
    val isActive: Boolean
        get() = status == InAppDownloadStatus.QUEUED || status == InAppDownloadStatus.DOWNLOADING

    val isCompleted: Boolean
        get() = status == InAppDownloadStatus.COMPLETED

    val canOpen: Boolean
        get() = isCompleted && !savedUri.isNullOrBlank()
}
