package com.ehan.downloaders.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ehan.downloaders.download.DownloadEngine
import com.ehan.downloaders.download.InAppDownload
import com.ehan.downloaders.download.InAppDownloadStatus
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.UiEvent
import com.ehan.downloaders.ui.MainViewModel
import com.ehan.downloaders.ui.icons.Icons
import com.ehan.downloaders.util.Format

@Composable
fun DownloadsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val downloads by DownloadEngine.downloads.collectAsStateWithLifecycle(
        lifecycleOwner = lifecycleOwner,
    )
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle(
        lifecycleOwner = lifecycleOwner,
    )
    val active = downloads.filter { it.isActive }
    val finished = downloads.filterNot { it.isActive }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Unduhan",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Progres unduhan berjalan langsung di aplikasi ini, tanpa aplikasi download bawaan. " +
                "Maksimal ${preferences.maxConcurrentDownloads} unduhan berjalan bersamaan.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )

        if (downloads.isEmpty()) {
            EmptyDownloads()
        } else {
            if (active.isNotEmpty()) {
                SectionHeader(
                    title = "Sedang berjalan",
                    count = active.size,
                    actionLabel = "Batalkan semua",
                    onAction = {
                        viewModel.cancelAllDownloads()
                        viewModel.notify(
                            UiEvent(
                                message = "Semua unduhan aktif dibatalkan.",
                                type = ToastType.INFO,
                            ),
                        )
                    },
                )
                active.forEach { item ->
                    DownloadCard(
                        item = item,
                        onCancel = { viewModel.cancelDownload(item.id) },
                        onRetry = {
                            if (viewModel.retryDownload(context, item.id)) {
                                viewModel.notify(
                                    UiEvent(
                                        message = "Mengulang unduhan…",
                                        type = ToastType.INFO,
                                    ),
                                )
                            }
                        },
                        onOpen = {
                            val error = viewModel.openDownload(context, item.id)
                            if (error != null) {
                                viewModel.notify(UiEvent(message = error, type = ToastType.ERROR))
                            }
                        },
                        onRemove = { viewModel.removeDownload(item.id) },
                    )
                }
            }

            if (finished.isNotEmpty()) {
                SectionHeader(
                    title = "Selesai & gagal",
                    count = finished.size,
                    actionLabel = "Bersihkan",
                    onAction = { viewModel.clearFinishedDownloads() },
                )
                finished.forEach { item ->
                    DownloadCard(
                        item = item,
                        onCancel = { viewModel.cancelDownload(item.id) },
                        onRetry = {
                            if (viewModel.retryDownload(context, item.id)) {
                                viewModel.notify(
                                    UiEvent(
                                        message = "Mengulang unduhan…",
                                        type = ToastType.INFO,
                                    ),
                                )
                            }
                        },
                        onOpen = {
                            val error = viewModel.openDownload(context, item.id)
                            if (error != null) {
                                viewModel.notify(UiEvent(message = error, type = ToastType.ERROR))
                            }
                        },
                        onRemove = { viewModel.removeDownload(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(7.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                .padding(horizontal = 7.dp, vertical = 2.dp),
        ) {
            Text(
                text = count.toString(),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onAction) {
            Text(text = actionLabel, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DownloadCard(
    item: InAppDownload,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val accent = when (item.status) {
        InAppDownloadStatus.COMPLETED -> colors.primary
        InAppDownloadStatus.FAILED -> colors.error
        InAppDownloadStatus.CANCELED -> colors.onSurfaceVariant
        else -> colors.primary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!item.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = when (item.mediaType.uppercase()) {
                                "IMAGE" -> Icons.Photo
                                "AUDIO" -> Icons.AudioFile
                                else -> Icons.VideoFile
                            },
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        color = colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = statusLine(item),
                        color = when (item.status) {
                            InAppDownloadStatus.FAILED -> colors.error
                            InAppDownloadStatus.COMPLETED -> colors.primary
                            else -> colors.onSurfaceVariant
                        },
                        fontSize = 11.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
                StatusBadge(status = item.status, accent = accent)
            }

            if (item.isActive) {
                val indeterminate = item.status == InAppDownloadStatus.QUEUED || item.totalBytes <= 0L
                if (indeterminate) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { item.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = bytesLine(item),
                        color = colors.onSurfaceVariant,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onCancel,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 8.dp,
                            vertical = 0.dp,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Close,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Batalkan", fontSize = 11.5.sp)
                    }
                }
            } else {
                if (item.status == InAppDownloadStatus.FAILED) {
                    Text(
                        text = item.error ?: "Unduhan gagal.",
                        color = colors.error,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                    )
                } else if (item.status == InAppDownloadStatus.COMPLETED) {
                    Text(
                        text = item.savedPath ?: "Tersimpan di Downloads/${item.storageFolder}",
                        color = colors.onSurfaceVariant,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.status == InAppDownloadStatus.COMPLETED) {
                        TextButton(onClick = onOpen) {
                            Icon(
                                imageVector = Icons.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(text = "Buka", fontSize = 12.sp)
                        }
                    } else {
                        TextButton(onClick = onRetry) {
                            Icon(
                                imageVector = Icons.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(text = "Ulangi", fontSize = 12.sp)
                        }
                    }
                    TextButton(onClick = onRemove) {
                        Text(text = "Hapus", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: InAppDownloadStatus, accent: androidx.compose.ui.graphics.Color) {
    val label = when (status) {
        InAppDownloadStatus.QUEUED -> "Antre"
        InAppDownloadStatus.DOWNLOADING -> "Aktif"
        InAppDownloadStatus.COMPLETED -> "Selesai"
        InAppDownloadStatus.FAILED -> "Gagal"
        InAppDownloadStatus.CANCELED -> "Batal"
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun statusLine(item: InAppDownload): String {
    val source = item.source.takeIf { it.isNotBlank() }?.uppercase() ?: "MEDIA"
    val kind = when (item.mediaType.uppercase()) {
        "VIDEO" -> "Video"
        "IMAGE" -> "Foto"
        "AUDIO" -> "Audio"
        else -> "Media"
    }
    return when (item.status) {
        InAppDownloadStatus.QUEUED -> "$kind · $source · menunggu antrean"
        InAppDownloadStatus.DOWNLOADING -> "$kind · $source"
        InAppDownloadStatus.COMPLETED -> "$kind · $source · tersimpan"
        InAppDownloadStatus.CANCELED -> "$kind · $source · dibatalkan"
        InAppDownloadStatus.FAILED -> "$kind · $source · gagal"
    }
}

private fun bytesLine(item: InAppDownload): String {
    if (item.status == InAppDownloadStatus.QUEUED) return "Menunggu slot unduhan…"
    if (item.totalBytes > 0L) {
        val percent = (item.progress * 100f).toInt().coerceIn(0, 100)
        return "$percent% · ${Format.fileSize(item.bytesDownloaded)} / ${Format.fileSize(item.totalBytes)} · ${Format.speed(item.speedBytesPerSec)}"
    }
    return "${Format.fileSize(item.bytesDownloaded)} · ${Format.speed(item.speedBytesPerSec)}"
}

@Composable
private fun EmptyDownloads() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(22.dp))
            .background(colors.surface)
            .padding(horizontal = 22.dp, vertical = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(colors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Download2,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = "Belum ada unduhan",
            color = colors.onSurface,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Tempel link di Beranda, pilih kualitas, lalu pantau progresnya di sini.",
            color = colors.onSurfaceVariant,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
        )
    }
}

/** Ringkasan kecil yang muncul di atas navigasi saat ada unduhan berjalan. */
@Composable
fun ActiveDownloadBanner(
    tasks: List<InAppDownload>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tasks.isEmpty()) return

    val colors = MaterialTheme.colorScheme
    val current = tasks.firstOrNull { it.status == InAppDownloadStatus.DOWNLOADING }
        ?: tasks.first()
    val knownTotal = tasks.sumOf { if (it.totalBytes > 0) it.totalBytes else 0L }
    val downloaded = tasks.sumOf { it.bytesDownloaded }
    val progress = if (knownTotal > 0) {
        (downloaded.toFloat() / knownTotal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Download,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (tasks.size > 1) "Mengunduh ${tasks.size} media" else current.title,
                    color = colors.onSurface,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (knownTotal > 0) {
                        "${(progress * 100f).toInt()}% · ${Format.fileSize(downloaded)} / ${Format.fileSize(knownTotal)}"
                    } else {
                        "${Format.fileSize(current.bytesDownloaded)} · ${Format.speed(current.speedBytesPerSec)}"
                    },
                    color = colors.onSurfaceVariant,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                )
                Spacer(Modifier.height(6.dp))
                if (knownTotal > 0) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Lihat",
                color = colors.primary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
