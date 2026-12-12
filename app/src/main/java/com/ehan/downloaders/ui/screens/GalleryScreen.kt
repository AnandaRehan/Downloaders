package com.ehan.downloaders.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.custom.ExceptionKu
import com.ehan.downloaders.GalleryViewModel
import com.ehan.downloaders.data.DownloadItem
import com.ehan.downloaders.ui.icons.Icons
import com.ehan.downloaders.util.Format
import com.ehan.downloaders.util.MediaFiles
import kotlinx.coroutines.delay

enum class MediaFilter(val label: String, val typeKey: String?) {
    ALL("Semua", null),
    VIDEO("🎬 Video", "VIDEO"),
    IMAGE("🖼️ Foto", "IMAGE"),
    AUDIO("🎵 Audio", "AUDIO")
}

@Composable
fun GalleryScreen(vm: GalleryViewModel, modifier: Modifier = Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val items by vm.items.collectAsStateWithLifecycle(lifecycleOwner = lifecycleOwner) // : List<com.ehan.downloaders.data.DownloadItem>
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var selectedFilter by remember { mutableStateOf(MediaFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var previewMedia by remember { mutableStateOf<DownloadItem?>(null) }

    BackHandler {
        when {
            previewMedia != null -> previewMedia = null
            searchQuery.isNotEmpty() -> searchQuery = ""
        }
    }

    // Cek ulang setiap kali layar Gallery aktif agar item yang berkasnya
    // dihapus dari luar aplikasi (Galeri/pengelola berkas) langsung hilang.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        vm.pruneMissing()
    }

    // Pencarian diterapkan dulu, lalu filter tipe. Dengan begitu angka pada
    // chip ikut menyesuaikan hasil pencarian.
    val searchedItems = remember(items, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            items
        } else {
            items.filter { item ->
                item.title.contains(query, ignoreCase = true) ||
                    item.source.contains(query, ignoreCase = true) ||
                    item.sourceUrl.contains(query, ignoreCase = true) ||
                    item.type.contains(query, ignoreCase = true) ||
                    typeLabel(item.type).contains(query, ignoreCase = true)
            }
        }
    }

    val filteredList = remember(searchedItems, selectedFilter) {
        if (selectedFilter.typeKey == null) {
            searchedItems
        } else {
            searchedItems.filter { it.type.equals(selectedFilter.typeKey, ignoreCase = true) }
        }
    }

    val videoCount = remember(searchedItems) {
        searchedItems.count { it.type.equals("VIDEO", ignoreCase = true) }
    }
    val imageCount = remember(searchedItems) {
        searchedItems.count { it.type.equals("IMAGE", ignoreCase = true) }
    }
    val audioCount = remember(searchedItems) {
        searchedItems.count { it.type.equals("AUDIO", ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp),
    ) {
        if (items.isEmpty()) {
            EmptyGallery()
        } else {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Cari judul, sumber, atau link...",
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Search,
                        contentDescription = "Cari media",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Close,
                                contentDescription = "Hapus pencarian",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                    focusedContainerColor = colors.surfaceVariant.copy(alpha = 0.35f),
                    unfocusedContainerColor = colors.surfaceVariant.copy(alpha = 0.35f),
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant.copy(alpha = 0.5f),
                    cursorColor = colors.primary,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MediaFilter.values().forEach { filter ->
                    val isSelected = filter == selectedFilter
                    val count = when (filter) {
                        MediaFilter.ALL -> searchedItems.size
                        MediaFilter.VIDEO -> videoCount
                        MediaFilter.IMAGE -> imageCount
                        MediaFilter.AUDIO -> audioCount
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text("${filter.label} ($count)")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) null else BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
            if (filteredList.isEmpty()) {
                EmptySearchResult(
                    searchQuery = searchQuery,
                    hasFilter = selectedFilter != MediaFilter.ALL,
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(150.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        GalleryCard(
                            item = item,
                            onClick = {
                                previewMedia = item
                            },
                        )
                    }
                }
            }
        }
    }

    previewMedia?.let { media ->
        MediaPreviewDialog(
            context = context,
            media = media,
            accentColor = colors.primary,
            onDismiss = { previewMedia = null },
            onOpenInApp = { isUrl ->
                if (isUrl) {
                    openMediaUrl(context, media)
                } else {
                    openMediaFile(context, media)
                }
            },
            onShare = {
                shareMedia(context, media)
            },
            onOpenDownloaded = {
                openDownloaded(context, media)
            }
        )
    }
}

@Composable
fun MediaPreviewDialog(
    context: Context,
    media: DownloadItem,
    accentColor: Color,
    onDismiss: () -> Unit,
    onOpenInApp: (Boolean) -> Unit,
    onShare: () -> Unit,
    onOpenDownloaded: () -> Unit,
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            color = Color.Black
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Close, contentDescription = "Tutup")
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onShare,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.ShareFill, contentDescription = "Bagikan")
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    when (media.type.uppercase()) {
                        "VIDEO" -> {
                            val videoPlayUrl = MediaFiles.resolve(context, media.filePath)?.toString()
                                ?: media.filePath
                            InlineVideoPlayer(
                                context = context,
                                videoUrl = videoPlayUrl,
                                thumbnailUrl = media.thumbnailUrl,
                                fileName = media.title,
                                badgeLabel = "${media.source.uppercase()} VIDEO",
                            )
                        }
                        "IMAGE" -> {
                            val imageModel: Any = MediaFiles.resolve(context, media.filePath)
                                ?: media.thumbnailUrl
                                ?: media.filePath
                            AsyncImage(
                                model = imageModel,
                                contentDescription = media.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        else -> {
                            val audioUrl = MediaFiles.resolve(context, media.filePath)?.toString()
                                ?: media.filePath
                            InlineAudioPlayer(
                                context = context,
                                audioUrl = audioUrl,
                                title = media.title,
                                subtitle = "${media.source.uppercase()} Audio MP3 • ${media.fileSizeFormatted.orEmpty()}",
                                accentColor = accentColor,
                            )
                        }
                    }
                }
                if (media.sourceUrl.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Link,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = media.sourceUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = accentColor,
                            textDecoration = TextDecoration.Underline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).clickable {
                                onOpenInApp(true)
                            }
                        )
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("Link", media.sourceUrl))
                                Toast.makeText(context, "Link disalin ke clipboard", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.ContentCopy,
                                contentDescription = "Salin Tautan",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Platform: ${media.source.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        media.fileSizeFormatted?.let {
                            Text(
                                text = "Ukuran: $it",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenInApp(false) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.OpenInNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buka Berkas", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun InlineAudioPlayer(
    context: Context,
    audioUrl: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    var player by remember(audioUrl) { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember(audioUrl) { mutableStateOf(false) }
    var isPlaying by remember(audioUrl) { mutableStateOf(false) }
    var durationMs by remember(audioUrl) { mutableStateOf(0) }
    var positionMs by remember(audioUrl) { mutableStateOf(0) }
    var isSeeking by remember(audioUrl) { mutableStateOf(false) }
    var loadError by remember(audioUrl) { mutableStateOf<String?>(null) }

    DisposableEffect(audioUrl) {
        val mp = MediaPlayer()
        player = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(context, Uri.parse(audioUrl))
            mp.setOnPreparedListener {
                loadError = null
                isPrepared = true
                durationMs = it.duration.coerceAtLeast(0)
            }
            mp.setOnCompletionListener {
                isPlaying = false
                positionMs = durationMs
            }
            mp.setOnErrorListener { _, _, _ ->
                isPrepared = false
                isPlaying = false
                loadError = "Audio tidak bisa diputar."
                true
            }
            mp.prepareAsync()
        } catch (err: Exception) {
            val errMsg = err.message
            loadError = errMsg ?: "Audio tidak bisa diputar."
            if (AppConfig.ISDEBUG && errMsg != null) {
                Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
            }
        }
        onDispose {
            runCatching { mp.release() }
            player = null
        }
    }

    // Sinkronkan posisi slider dengan pemutar.
    LaunchedEffect(isPlaying, isPrepared) {
        while (isPlaying && isPrepared) {
            if (!isSeeking) {
                positionMs = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)
            }
            delay(300)
        }
    }

    // Jeda otomatis saat aplikasi pindah ke background.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        runCatching { player?.pause() }
        isPlaying = false
    }

    fun togglePlayback() {
        val mp = player ?: return
        if (!isPrepared) return
        if (isPlaying) {
            runCatching { mp.pause() }
            isPlaying = false
        } else {
            runCatching { mp.start() }
            isPlaying = true
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.MusicNote,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(54.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!isPrepared) {
            if (loadError != null) {
                Icon(
                    imageVector = Icons.VolumeOffFill,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = loadError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                )
            } else {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Menyiapkan audio…",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f),
                )
            }
        } else {
            Slider(
                value = if (durationMs > 0) {
                    positionMs.coerceIn(0, durationMs).toFloat()
                } else {
                    0f
                },
                onValueChange = { value ->
                    isSeeking = true
                    positionMs = value.toInt()
                },
                onValueChangeFinished = {
                    player?.let { mp -> runCatching { mp.seekTo(positionMs) } }
                    isSeeking = false
                },
                valueRange = 0f..(if (durationMs > 0) durationMs.toFloat() else 1f),
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatMediaDuration(positionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                )
                Text(
                    text = formatMediaDuration(durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            IconButton(
                onClick = { togglePlayback() },
                modifier = Modifier.size(64.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.PauseFill else Icons.PlayArrowFill,
                    contentDescription = if (isPlaying) "Jeda Audio" else "Putar Audio",
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

private fun formatMediaDuration(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

@Composable
fun InlineVideoPlayer(
    context: Context,
    videoUrl: String,
    thumbnailUrl: String? = null,
    fileName: String? = null,
    badgeLabel: String = "🎬 VIDEO",
    modifier: Modifier = Modifier,
) {
    var isPlaying by remember(videoUrl) { mutableStateOf(false) }
    var isPrepared by remember(videoUrl) { mutableStateOf(false) }
    var isBuffering by remember(videoUrl) { mutableStateOf(false) }
    var isMuted by remember(videoUrl) { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<android.media.MediaPlayer?>(null) }

    DisposableEffect(videoUrl) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (err: Exception) {
                val errMsg = err.message
                if (AppConfig.ISDEBUG && errMsg != null) {
                    Toast.makeText(
                        context,
                        errMsg,
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0B0F19))
    ) {
        if (isPlaying || isPrepared) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        videoViewRef = this
                        setVideoURI(Uri.parse(videoUrl))
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            isPrepared = true
                            isBuffering = false
                            if (isPlaying) {
                                start()
                            }
                        }
                        setOnErrorListener { _, _, _ ->
                            isBuffering = false
                            isPlaying = false
                            true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        val vv = videoViewRef
                        if (vv != null && isPrepared) {
                            if (vv.isPlaying) {
                                vv.pause()
                                isPlaying = false
                            } else {
                                vv.start()
                                isPlaying = true
                            }
                        }
                    }
            )
        }

        if (!isPrepared && !thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = "Thumbnail Video",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top Bar: Badge & Quick Download
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.65f)
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isPrepared) {
                    IconButton(
                        onClick = {
                            isMuted = !isMuted
                            val vol = if (isMuted) 0f else 1f
                            try {
                                mediaPlayerRef?.setVolume(vol, vol)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.65f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (isMuted) {
                                Icons.VolumeOffFill
                            } else {
                                Icons.VolumeUpFill
                            },
                            contentDescription = "Suara",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
/**
        // Center Play / Pause / Buffering Overlay
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            if (isBuffering) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            } else if (!isPlaying) {
                IconButton(
                    onClick = {
                        isPlaying = true
                        if (!isPrepared) {
                            isBuffering = true
                        } else { 
                            videoViewRef?.start()
                        }
                    },
                    modifier = Modifier.size(58.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.65f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.PlayArrowFill,
                        contentDescription = "Putar Video",
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
*/
        if (isPlaying && isPrepared) {
            IconButton(
                onClick = {
                    videoViewRef?.pause()
                    isPlaying = false
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(34.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.6f),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.PauseFill,
                    contentDescription = "Jeda Video",
                    modifier = Modifier.size(18.dp)
                )
            }
        } else if (!isPlaying) {
            IconButton(
                onClick = {
                    isPlaying = true
                    if (!isPrepared) {
                        isBuffering = true
                    } else {
                        videoViewRef?.start()
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(34.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.6f),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.PlayArrowFill,
                    contentDescription = "Putar Video",
                    modifier = Modifier.size(18.dp)
               )
            }
        } else if (isBuffering) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 1.4.dp,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryCard(item: DownloadItem, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(colors.surfaceVariant),
            ) {
                if (item.thumbnailUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = iconFor(item.type),
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(34.dp),
                        )
                    }
                } else {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(colors.surface.copy(alpha = 0.9f))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = typeLabel(item.type),
                        color = colors.primary,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.PlayArrow,
                        contentDescription = "Buka",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                Text(
                    text = item.title,
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.source.uppercase(),
                        color = colors.primary,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Format.timeAgo(item.timestamp),
                        color = colors.onSurfaceVariant,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyGallery() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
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
                imageVector = Icons.Imagesmode,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = "Belum ada media",
            color = colors.onSurface,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Media yang selesai diunduh akan muncul di sini dan bisa langsung dibuka.",
            color = colors.onSurfaceVariant,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun EmptySearchResult(searchQuery: String, hasFilter: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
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
                imageVector = Icons.Search,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = "Media tidak ditemukan",
            color = colors.onSurface,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = if (searchQuery.isNotBlank()) {
                "Tidak ada media yang cocok dengan \"${searchQuery.trim()}\"" +
                    (if (hasFilter) " pada filter ini" else "") +
                    ". Coba kata kunci lain."
            } else {
                "Belum ada media pada filter ini."
            },
            color = colors.onSurfaceVariant,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
        )
    }
}

private fun typeLabel(type: String): String = when (type.lowercase()) {
    "video" -> "VIDEO"
    "image" -> "FOTO"
    "audio" -> "AUDIO"
    else -> "MEDIA"
}

private fun iconFor(type: String) = when (type.lowercase()) {
    "image" -> Icons.Photo
    "audio" -> Icons.AudioFile
    else -> Icons.VideoFile
}

private fun openDownloaded(context: Context, item: DownloadItem) {
    val mime = when (item.type.lowercase()) {
        "video" -> "video/mp4"
        "image" -> "image/jpeg"
        "audio" -> "audio/mpeg"
        else -> "*/*"
    }
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.parse(item.filePath), mime)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { err ->
            val msgErr = err.message
            if (AppConfig.ISDEBUG && msgErr != null) {
                Toast.makeText(
                    context,
                    msgErr,
                    Toast.LENGTH_LONG,
                ).show()
            } else {
                Toast.makeText(
                    context,
                    "Tidak ada aplikasi yang bisa membuka berkas ini.",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
}

/**
 * Buka berkas hasil unduhan dengan aplikasi yang sesuai.
 *
 * `DownloadItem.filePath` tidak selalu berupa path file di disk (bisa
 * `content://` MediaStore/FileProvider); resolusinya ada di [MediaFiles].
 */
private fun openMediaFile(context: Context, media: DownloadItem): Boolean {
    try {
        val uri = MediaFiles.resolve(context, media.filePath)
            ?: throw ExceptionKu("File tidak ditemukan")
        val mimeType = when (media.type.uppercase()) {
            "VIDEO" -> "video/*"
            "IMAGE" -> "image/*"
            "AUDIO" -> "audio/*"
            else -> "*/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        return true
    } catch (err: ExceptionKu) {
        Toast.makeText(
            context,
            err.message ?: "Tidak ada aplikasi yang bisa membuka berkas ini.",
            Toast.LENGTH_SHORT,
        ).show()
        return false
    } catch (err: Exception) {
        val msgerr = err.message
        if (AppConfig.ISDEBUG && msgerr != null) {
            Toast.makeText(
                context,
                msgerr,
                Toast.LENGTH_LONG,
            ).show()
        } else {
            Toast.makeText(
                context,
                "Tidak ada aplikasi yang bisa membuka berkas ini.",
                Toast.LENGTH_SHORT,
            ).show()
        }
        return false
    }
}

private fun openMediaUrl(context: Context, media: DownloadItem): Boolean {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(media.sourceUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    } catch (err: ExceptionKu) {
        Toast.makeText(
            context,
            err.message ?: "Tidak ada aplikasi yang bisa membuka berkas ini.",
            Toast.LENGTH_SHORT,
        ).show()
        return false
    } catch (err: Exception) {
        val msgerr = err.message
        if (AppConfig.ISDEBUG && msgerr != null) {
            Toast.makeText(
                context,
                msgerr,
                Toast.LENGTH_LONG,
            ).show()
        } else {
            Toast.makeText(
                context,
                "Tidak ada aplikasi yang bisa membuka berkas ini.",
                Toast.LENGTH_SHORT,
            ).show()
        }
        return false
    }
}

private fun openMediaFileOrUrl(context: Context, media: DownloadItem) {
        if (openMediaFile(context, media)) {
            return
        }
        openMediaUrl(context, media)
}

private fun shareMedia(context: Context, media: DownloadItem) {
    try {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, media.title)
            if (AppConfig.ISDEBUG) {
                putExtra(
                    Intent.EXTRA_TEXT,
                    "🎬 ${media.title}\n\nLink: ${media.filePath}"
                )
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Media").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (err: Exception) {
        val msgErr = err.message
        if (AppConfig.ISDEBUG && msgErr != null) {
            Toast.makeText(
                context,
                msgErr,
                Toast.LENGTH_LONG,
            ).show()
        } else {
            Toast.makeText(
                context,
                "Tidak ada aplikasi yang bisa membuka berkas ini.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}