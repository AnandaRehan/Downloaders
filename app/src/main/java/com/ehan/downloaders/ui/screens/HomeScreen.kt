package com.ehan.downloaders.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
// import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.SelectionState
import androidx.compose.foundation.text.selection.rememberSelectionState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
//import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
// import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.ehan.downloaders.ui.theme.DownloadersTheme
import com.ehan.downloaders.ui.theme.AppPalette
import com.ehan.downloaders.ui.theme.BgSoft
import com.ehan.downloaders.ui.theme.Accent
import com.ehan.downloaders.ui.theme.Accent2
import com.ehan.downloaders.ui.theme.Danger
import com.ehan.downloaders.ui.theme.DarkInk
import com.ehan.downloaders.ui.theme.Border
import com.ehan.downloaders.ui.theme.BorderStrong
import com.ehan.downloaders.ui.theme.CardBg
import com.ehan.downloaders.ui.theme.InputBg
import com.ehan.downloaders.ui.theme.TextPrimary
import com.ehan.downloaders.ui.theme.TextMuted
import com.ehan.downloaders.ui.theme.TikTokColor
import com.ehan.downloaders.ui.MainViewModel
import com.ehan.downloaders.ui.icons.Icons
import com.ehan.downloaders.data.DownloadData
import com.ehan.downloaders.data.Providers
import com.ehan.downloaders.model.Author
import com.ehan.downloaders.model.HomeUiState
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.UiEvent
import com.ehan.downloaders.model.DurationToast
import com.ehan.downloaders.model.DownloadType
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.Stats
import com.ehan.downloaders.util.Format

@Composable
fun HomeScreen(
    text: String,
    counter: Int,
    onTextChange: (String) -> Unit,
    onReset: () -> Unit,
    onSend: () -> Unit,
    onClear: () -> Unit,
    onCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePalette = AppPalette.fromKey("EMERALD")
    val enabled = text.isNotBlank()

    Column(
        modifier = Modifier
          .fillMaxSize()
          .imePadding() // Menyesuaikan tinggi layar saat keyboard muncul
          .verticalScroll(rememberScrollState())
          .padding(24.dp),
       // verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Text(
                text = "Lashint Downloader 1",
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        Spacer(Modifier.height(21.dp))

        Spacer(Modifier.height(8.dp))
    
        Surface(
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 8.dp, // Tinggi bayangan agar terlihat melayang
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_input_field"),
                    placeholder = {
                        Text(
                            text = "Tempel Linknya Disini",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        focusedBorderColor = activePalette.previewPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (enabled) {
                                Brush.linearGradient(
                                    listOf(
                                        activePalette.previewPrimary,
                                        activePalette.previewSecondary
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onSend,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Analisa",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    /*
                    IconButton(
                        onClick = onSend,
                        enabled = enabled,
                        modifier = Modifier.testTag("send_message_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Send,
                            contentDescription = "Kirim"
                        )
                    }*/
                }
            }
        }
        Text(
            text = "Starter Jetpack Compose dengan Material 3 dan Navigation Compose.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(32.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Nilai counter",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = counter.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = onReset) {
            Text("Reset")
        }
    }
}

@Composable
fun MultiDownloaderContent(
    viewModel: MainViewModel,
    scrollState: ScrollState = rememberScrollState(),
    startDownload: (DownloadOption) -> Unit,
    openSource: (String) -> Unit
) {
    val wide = false

    Column(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF0D0F17)) // Warna background gelap utama
          .padding(16.dp),
       verticalArrangement = Arrangement.spacedBy(21.dp),
       horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. PEMBUNGKUS INPUT & TOMBOL DOWNLOAD (Seperti di gambar)
        SearchCard(viewModel = viewModel)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val state = viewModel.uiState) {
                HomeUiState.Idle -> EmptyState(compact = true)

                is HomeUiState.Loading -> StateCard(
                    loading = true,
                    message = state.message,
                    detail = "Biasanya selesai dalam beberapa detik.",
                )

                is HomeUiState.Error -> StateCard(
                    loading = false,
                    message = "Gagal mengambil media dari ${state.provider.name}",
                    detail = state.message,
                    onRetry = viewModel::retry,
                )

                is HomeUiState.Success -> ResultCard(
                    notify = viewModel::notify,
                    result = state.result,
                    wide = wide,
                    onDownload = startDownload,
                    onOpenSource = openSource,
                )

                else -> EmptyState(compact = false)
            }
        } 
    }
}

private data class Step(val number: String, val title: String, val body: String)

@Composable
private fun EmptyState(compact: Boolean) {
    val steps = listOf(
        Step("01", "Tempel link", "Salin link video dari aplikasi atau browser, lalu tempel di kolom atas."),
        Step("02", "Pilih kualitas", "Tersedia HD tanpa watermark, SD, versi watermark, dan audio MP3."),
        Step("03", "Unduh & simpan", "Klik tombol unduhan. Berkas akan masuk ke folder Downloads."),
    )

    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(13.dp), modifier = Modifier.padding(top = 30.dp)) {
            steps.forEach { StepCardr(it) }
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(13.dp), modifier = Modifier.padding(top = 40.dp)) {
            steps.forEach { step ->
                Box(Modifier.weight(1f)) { StepCardr(step) }
            }
        }
    }
}

@Composable
private fun StepCardr(step: Step) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, Border, RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.055f), Color.White.copy(alpha = 0.015f)),
                ),
            )
            .padding(20.dp),
    ) {
        Column {
            Text(
                text = step.number,
                color = Accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(text = step.title, color = TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(text = step.body, color = TextMuted, fontSize = 12.5.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun StateCard(
    loading: Boolean,
    message: String,
    detail: String,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 38.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Border, RoundedCornerShape(24.dp))
            .background(CardBg.copy(alpha = 0.72f))
            .padding(horizontal = 24.dp, vertical = 46.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(38.dp), color = Accent, strokeWidth = 3.dp)
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Danger.copy(alpha = 0.14f))
                    .border(1.dp, Danger.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "!", color = Danger, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = message,
            color = TextPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = detail,
            color = TextMuted,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            Spacer(Modifier.height(12.dp))
            GhostButton(text = "Coba lagi", onClick = onRetry)
        }
    }
}

@Composable
private fun GhostButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        color = TextMuted,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, Border, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
    )
}

@Composable
private fun ResultCard(
    notify: (UiEvent) -> Unit,
    result: com.ehan.downloaders.model.MediaResult,
    wide: Boolean,
    onDownload: (DownloadOption) -> Unit,
    onOpenSource: (String) -> Unit,
) {
    val provider = Providers.get(result.platform)
    val brand = provider?.color?.let { Color(it) } ?: TikTokColor
    val platformName = provider?.name ?: result.platform

    val cardModifier = Modifier
        .fillMaxWidth()
        .padding(top = 38.dp)
        .clip(RoundedCornerShape(24.dp))
        .border(1.dp, Border, RoundedCornerShape(24.dp))
        .background(CardBg.copy(alpha = 0.72f))

    if (wide && false) {/*
        Row(modifier = cardModifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            Box(Modifier.width(250.dp)) {
                MediaPreview(result, brand, platformName, wide = true)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ResultDetails(result, wide, onDownload, onOpenSource)
            }
        }*/
            Text("resulkt")
    } else {
        Column(modifier = cardModifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MediaPreview(result, brand, platformName, wide = false)
            ResultDetails(
                notify = { uiState ->
                    notify(uiState)
                },
                result = result,
                wide = wide,
                onDownload = onDownload,
                onOpenSource = onOpenSource,
            )
        }
    }
}

@Composable
private fun ResultDetails(
    notify: (UiEvent) -> Unit,
    result: com.ehan.downloaders.model.MediaResult,
    wide: Boolean,
    onDownload: (DownloadOption) -> Unit,
    onOpenSource: (String) -> Unit,
    scope: CoroutineScope = rememberCoroutineScope(),
) {
    val clipboard = LocalClipboard.current
    val caption = result.title // : String
    var full by remember { mutableStateOf<Boolean>(false) } // : Boolean
    var disabled1 by remember { mutableStateOf(false) } // : Boolean
    var disabled2 by remember { mutableStateOf(false) } // : Boolean
    IconButton(
        onClick = {
            disabled1 = true
            scope.launch {
                val clipData = ClipData.newPlainText("label", caption)
                clipboard.setClipEntry(ClipEntry(clipData))
                notify(UiEvent(message = "Copied", type = ToastType.SUCCESS, duration = DurationToast.Millis(2000)))
                delay(2000)
                disabled1 = false
            }
        },
        enabled = !disabled1,
    ) {
        Icon(
            imageVector = Icons.ContentCopy,
            contentDescription = "Copy"
        )
    }

    Box(
        modifier = Modifier
          .clickable(
              onClick = {
                  full = !full
              }
          )
    ) {
        if (full) {
            Text(
                text = caption,
                color = TextPrimary,
                fontSize = if (wide) 21.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = if (wide) 30.sp else 26.sp,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Text(
                text = caption,
                color = TextPrimary,
                fontSize = if (wide) 21.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = if (wide) 30.sp else 26.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    AuthorRow(
        author = result.author,
        notify = { (message, type) ->
            notify(UiEvent(message = message, type = type))
        },
        scope = scope
    )
    StatsGrid(result.stats, wide)
    DownloadGrid(result.downloads, wide, onDownload)

    if (Format.safeUrl(result.sourceUrl) != null) {
        Text(
            text = "Buka halaman asli ↗",
            color = TextMuted,
            fontSize = 12.sp,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clickable(
                    enabled = !disabled2,
                ){
                    disabled2 = true
                    onOpenSource(result.sourceUrl)
                    scope.launch {
                        delay(2000)
                        disabled2 = false
                    }
                },
        )
    }
}

@Composable
private fun MediaPreview(
    result: com.ehan.downloaders.model.MediaResult,
    brand: Color,
    platformName: String,
    wide: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(if (wide) 3f / 4f else 16f / 9f)
            .clip(RoundedCornerShape(16.dp))
            .background(InputBg),
    ) {
        if (result.thumbnail.isNotBlank()) {
            AsyncImage(
                model = result.thumbnail,
                contentDescription = "Pratinjau media",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.VideoFile,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(46.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(CircleShape)
                .background(Color(0xCC040913))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(brand))
            Spacer(Modifier.width(6.dp))
            Text(text = platformName, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        val duration = Format.duration(result.duration)
        if (duration.isNotBlank()) {
            Text(
                text = duration,
                color = TextPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xD1040913))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun AuthorRow(author: Author, notify: (UiEvent) -> Unit, scope: CoroutineScope = rememberCoroutineScope()) {
   // val selectionState = rememberSelectionState()
    val clipboard = LocalClipboard.current

    var disabled1 by remember { mutableStateOf(false) } // : Boolean
    var disabled2 by remember { mutableStateOf(false) } // : Boolean
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (author.avatar.isNotBlank()) {
            AsyncImage(
                model = author.avatar,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(1.dp, BorderStrong, CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Accent, Accent2))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = author.name.take(1).uppercase(),
                    color = DarkInk,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Box(
                modifier = Modifier
                    .clickable(
                        onClick = {
                            disabled1 = true
                            scope.launch {
                                val clipData = ClipData.newPlainText("label", author.name)
                                clipboard.setClipEntry(ClipEntry(clipData))
                                notify(UiEvent(message = "Copied", type = ToastType.SUCCESS, duration = DurationToast.Millis(2000)))
                                delay(2000)
                                disabled1 = false
                            }
                        },
                        enabled = !disabled1,
                    )
            ) {
                Text(
                    text = author.name,
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (author.username.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clickable(
                            onClick = {
                                disabled2 = true
                                scope.launch {
                                    val clipData = ClipData.newPlainText("label", author.username)
                                    clipboard.setClipEntry(ClipEntry(clipData))
                                    notify(UiEvent(message = "Copied", type = ToastType.SUCCESS, duration = DurationToast.Millis(2000)))
                                    delay(2000)
                                    disabled2 = false
                                }
                            },
                            enabled = !disabled2,
                        )
                ) {
                    Text(
                        text = author.username,
                        color = TextMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(stats: Stats, wide: Boolean) {
    val entries = listOf(
        "Tayangan" to stats.views,
        "Suka" to stats.likes,
        "Komentar" to stats.comments,
        "Bagikan" to stats.shares,
    ).filter { it.second > 0 }
    if (entries.isEmpty()) return

    @Composable
    fun cell(label: String, value: Long, modifier: Modifier) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(11.dp))
                .border(1.dp, Border, RoundedCornerShape(11.dp))
                .background(Color.White.copy(alpha = 0.035f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = Format.compact(value),
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(text = label, color = TextMuted, fontSize = 10.5.sp)
        }
    }

    if (wide) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            entries.forEach { (label, value) -> cell(label, value, Modifier.weight(1f)) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (label, value) -> cell(label, value, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun DownloadGrid(
    items: List<DownloadOption>,
    wide: Boolean,
    onDownload: (DownloadOption) -> Unit,
) {
    if (items.isEmpty()) {
        Text(text = "Tidak ada tautan unduhan untuk media ini.", color = TextMuted, fontSize = 12.5.sp)
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items.filter { it.accent }.forEach { option ->
            DownloadButton(option = option, modifier = Modifier.fillMaxWidth(), onClick = { onDownload(option) })
        }
        val columns = if (wide) 2 else 1
        items.filterNot { it.accent }.chunked(columns).forEach { chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                chunk.forEach { option ->
                    DownloadButton(option = option, modifier = Modifier.weight(1f), onClick = { onDownload(option) })
                }
            }
        }
    }
}

@Composable
private fun DownloadButton(option: DownloadOption, modifier: Modifier, onClick: () -> Unit, scope: CoroutineScope = rememberCoroutineScope()) {
    var disabled1 by remember { mutableStateOf(false) } // : Boolean
    val shape = RoundedCornerShape(13.dp)
    val backgroundModifier = if (option.accent) {
        Modifier.background(
            Brush.linearGradient(listOf(Accent.copy(alpha = 0.16f), Accent2.copy(alpha = 0.16f))),
            shape,
        )
    } else {
        Modifier.background(Color.White.copy(alpha = 0.035f), shape)
    }

    Row(
        modifier = modifier
            .clip(shape)
            .border(1.dp, if (option.accent) Accent.copy(alpha = 0.38f) else Border, shape)
            .then(backgroundModifier)
            .clickable(
                onClick = {
                disabled1 = true
                onClick()
                scope.launch {
                    delay(2000)
                    disabled1 = false
                }
            },
                      enabled = !disabled1,
                      )
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (option.accent) DarkInk.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.07f)),
            contentAlignment = Alignment.Center,
        ) {
            val icon: ImageVector = when (option.type) {
                DownloadType.AUDIO -> Icons.AudioFile
                DownloadType.IMAGE -> Icons.Photo
                DownloadType.VIDEO -> Icons.VideoFile
                else -> Icons.Download
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (option.accent) Color(0xFFD7FFF8) else Accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text(text = option.label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            if (option.sublabel.isNotBlank()) {
                Text(
                    text = option.sublabel,
                    color = if (option.accent) TextPrimary.copy(alpha = 0.68f) else TextMuted,
                    fontSize = 11.sp,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .then(
                    if (option.accent) {
                        Modifier.background(Brush.linearGradient(listOf(Accent, Accent2)))
                    } else {
                        Modifier.border(1.dp, Border, CircleShape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {/**
            Text(
                text = "↓",
                color = if (option.accent) DarkInk else Accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )**/
            Icon(
                imageVector = Icons.ArrowDownward,
                contentDescription = null,
                tint = if (option.accent) DarkInk else Accent,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun SearchCard(viewModel: MainViewModel, scope: CoroutineScope = rememberCoroutineScope()) {
    var disabled1 by remember { mutableStateOf(false) } // : Boolean
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF161926), // Warna isi pembungkus
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), // Border tipis
        shadowElevation = 8.dp, // Efek mengambang
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Kolom Input Link
            LinkInputField(
                urlText = viewModel.url,
                onUrlChange = viewModel::onUrlChange,
                notify = viewModel::notify
            )

            // Tombol Download dengan Gradasi Cyan ke Ungu
            Button(
                onClick = {
                    disabled1 = true
                    scope.launch {
                        viewModel.submit()
                        delay(2000)
                        disabled1 = false
                    }
                },
                enabled = !disabled1,
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
            ) {
                Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF6EE7B7), Color(0xFFA78BFA))
                            )
                        ),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        text = "Analisa",
                        color = Color.Black,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}

/**
@Composable
fun MultiDownloaderConten(
    tikwmService: TikwmService = TikwmService(),
    scrollState: ScrollState = rememberScrollState(),
    dataDownload: DownloadData?,
    isRequest: Boolean,
    urlText: String,
    counter: Int,
    enabledSend: Boolean,
    onTextChange: (String) -> Unit,
    onReset: () -> Unit,
    onSend: () -> Unit,
    onClear: () -> Unit,
    onCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // State untuk mengatur apakah kartu panduan 01-03 ditampilkan atau hilang
    Column(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF0D0F17)) // Warna background gelap utama
          .padding(16.dp),
       verticalArrangement = Arrangement.spacedBy(21.dp),
       horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. PEMBUNGKUS INPUT & TOMBOL DOWNLOAD (Seperti di gambar)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF161926), // Warna isi pembungkus
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), // Border tipis
            shadowElevation = 8.dp, // Efek mengambang
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kolom Input Link
                LinkInputField(
                    urlText = urlText,
                    onUrlChange = onTextChange,
                    notify = { message, type ->
                        
                    }
                )

                // Tombol Download dengan Gradasi Cyan ke Ungu
                Button(
                    onClick = onSend,
                    enabled = enabledSend,
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                          .fillMaxSize()
                          .background(
                              Brush.horizontalGradient(
                                  colors = listOf(Color(0xFF6EE7B7), Color(0xFFA78BFA))
                              )
                            ),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        Text(
                            text = "Analisa",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

        // 2. PEMBUNGKUS KARTU LANGKAH 01, 02, 03 (Bisa dihilangkan & dimunculkan)
            if (isRequest) {
                Text(
                    text = "LOADING",
                    style = MaterialTheme.typography.titleLarge
                )
            } else if (dataDownload != null) {
                ContentInScroll {
                    Text(
                        text = dataDownload.dataUrai.desc,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepCard(
                        number = "01",
                        title = "Tempel link",
                        description = "Salin link video dari aplikasi atau browser, lalu tempel di kolom atas."
                    )
                    StepCard(
                        number = "02",
                        title = "Pilih kualitas",
                        description = "Tersedia HD tanpa watermark, SD, versi watermark, dan audio MP3."
                    )
                    StepCard(
                        number = "03",
                        title = "Unduh & simpan",
                        description = "Klik tombol unduhan. Kalau terbuka tab baru, simpan lewat menu browser."
                   )
                }
            }
        }
    }
}
*/
@Composable
fun ContentInScroll(
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF151824), // Warna kartu gelap
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), // Garis tepi halus
        shadowElevation = 4.dp, // Bayangan ringan agar terlihat mengambang
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
    ) {
        content()
    }
}

// Komponen Pembungkus Reusable untuk Kartu 01, 02, 03
@Composable
fun StepCard(number: String, title: String, description: String) {
    ContentInScroll {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = number,
                color = Color(0xFF38BDF8), // Warna biru cyan untuk angka
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                color = Color(0xFF9CA3AF), // Warna abu-abu terang untuk deskripsi
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun LinkInputField(
    urlText: String,
    context: Context = LocalContext.current,
    onUrlChange: (String) -> Unit,
    notify: (UiEvent) -> Unit,
    scope: CoroutineScope = rememberCoroutineScope(),
    modifier: Modifier = Modifier
) {
    var disabled1 by remember { mutableStateOf(false) } // : Boolean
    var disabled2 by remember { mutableStateOf(false) } // : Boolean
    OutlinedTextField(
        value = urlText,
        onValueChange = onUrlChange,
        singleLine = true, // Agar teks memanjang ke samping & tidak turun baris
        placeholder = {
            Text(
                text = "Tempel link di sini...",
                color = Color(0xFF6B7280),
                maxLines = 1
            )
        },
        // 1. IKON KLIP DI SEBELAH KIRI
        leadingIcon = {
            Icon(
                imageVector = Icons.Link2,
                contentDescription = "Link Icon",
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(20.dp)
            )
        },
        // 2. TOMBOL HAPUS (X) & TOMBOL PASTE CLIPBOARD DI SEBELAH KANAN
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                // Tombol 'X' bulat kecil: HANYA muncul jika teks tidak kosong
                if (urlText.isNotEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { onUrlChange("") } // Mengosongkan teks saat diklik
                    ) {
                        Icon(
                            imageVector = Icons.Close,
                            contentDescription = "Hapus teks",
                            tint = Color(0xFFD1D5DB),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Tombol Kotak Paste Clipboard
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            enabled = !disabled1,
                        ) {
                            disabled1 = true
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val text = try {
                                clipboard.primaryClip?.let { clip ->
                                    if (clip.itemCount > 0) clip.getItemAt(0).text?.toString()?.trim() else null
                                }
                            } catch (e: Exception) {
                                null
                            }
                            if (!text.isNullOrBlank()) {
                                onUrlChange(text)
                                notify(UiEvent(message="Link ditempel dari clipboard.", type=ToastType.SUCCESS))
                            } else {
                                notify(UiEvent(
                                    message = "Clipboard kosong. Tempel manual dengan tombol paste di keyboard ya.",
                                    type = ToastType.ERROR,
                                ))
                            }
                            scope.launch {
                                delay(2000)
                                disabled1 = false
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.ContentPaste,
                            contentDescription = "Tempel dari clipboard",
                            tint = Color(0xFFD1D5DB),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        },
        // Pengaturan warna border (garis tepi menyala saat kolom diklik/fokus)
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color(0xFF0F121C),
            unfocusedContainerColor = Color(0xFF0F121C),
            focusedBorderColor = Color(0xFF38BDF8), // Border biru cyan saat aktif
            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
            cursorColor = Color(0xFF38BDF8)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    DownloadersTheme {
        HomeScreen(
            text = "",
            counter = 3,
            onTextChange = {},
            onSend = {},
            onClear = {},
            onCommand = {},
            onReset = {}
        )
    }
}