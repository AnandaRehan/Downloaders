package com.ehan.downloaders.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.collectLatest
import com.ehan.downloaders.model.HistoryItem
import com.ehan.downloaders.ui.MainViewModel
import com.ehan.downloaders.util.Format

@Composable
fun HistoriScreen(
    viewModel: MainViewModel,
    //navController: NavController // Tambahkan navController agar bisa navigasi
) {
    val history by viewModel.history.collectAsState()
/**
    // Mendengarkan event navigasi jika user mengklik item history
    LaunchedEffect(key1 = true) {
        viewModel.navigateToRouteEvent.collectLatest { route ->
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }*/

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val compact = maxWidth < 620.dp
            
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 980.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (compact) 16.dp else 24.dp)
                    .padding(top = if (compact) 18.dp else 24.dp, bottom = 48.dp),
            ) {
                HistorySection(
                    items = history,
                    compact = compact,
                    onOpen = { item -> 
                        // Panggil fungsi ViewModel saat item diklik
                        viewModel.openFromHistory(item)
                    },
                    onClear = viewModel::clearHistory,
                )
            }
        }
    }
}
/**
@Composable
fun HistoriScreen(viewModel: MainViewModel) {
    val history by viewModel.history.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
            BackgroundGlows()

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val compact = maxWidth < 620.dp
                val wide = maxWidth >= 860.dp
                val heroSize = if (compact) 32.sp else 42.sp

                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 980.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (compact) 16.dp else 24.dp)
                        .padding(top = if (compact) 18.dp else 24.dp, bottom = 48.dp),
                ) {
                    HistorySection(
                        items = history,
                        compact = compact,
                        onOpen = viewModel::openFromHistory,
                        onClear = viewModel::clearHistory,
                    )
                }
            }
    }
}
*/
@Composable
private fun GhostButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
    )
}

@Composable
private fun HistorySection(
    items: List<HistoryItem>,
    compact: Boolean,
    onOpen: (HistoryItem) -> Unit,
    onClear: () -> Unit,
) {
    if (items.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth().padding(top = 42.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(), 
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Riwayat terakhir", 
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp, 
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            GhostButton(text = "Hapus semua", onClick = onClear)
        }
        Spacer(Modifier.height(13.dp))
        
        // Menampilkan item secara rapi menggunakan chunking
        val columns = if (compact) 1 else 2
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items.take(8).chunked(columns).forEach { chunk ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    chunk.forEach { item ->
                        HistoryCard(
                            item = item, 
                            modifier = Modifier.weight(1f), 
                            onClick = { onOpen(item) }
                        )
                    }
                    // Jika baris terakhir ganjil (di mode 2 kolom), tambahkan spacer agar ukuran card tetap proporsional
                    if (chunk.size < columns) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
@Composable
private fun HistorySection(
    items: List<HistoryItem>,
    compact: Boolean,
    onOpen: (HistoryItem) -> Unit,
    onClear: () -> Unit,
) {
    if (items.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth().padding(top = 42.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Riwayat terakhir", color = Color(0xFFC9D6EE), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            GhostButton(text = "Hapus semua", onClick = onClear)
        }
        Spacer(Modifier.height(13.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            val columns = if (compact) 1 else 2
            items.take(8).chunked(columns).forEach { chunk ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    chunk.forEach { item ->
                        HistoryCard(item = item, modifier = Modifier.weight(1f), onClick = { onOpen(item) })
                    }
                }
            }
        }
    }
}*/

@Composable
private fun HistoryCard(item: HistoryItem, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item.thumbnail.isNotBlank()) {
            AsyncImage(
                model = item.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.platformName} · ${Format.timeAgo(item.time)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(text = "↻", color = MaterialTheme.colorScheme.primary, fontSize = 15.sp, modifier = Modifier.alpha(0.7f))
    }
}
