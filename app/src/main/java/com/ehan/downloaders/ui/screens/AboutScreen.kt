package com.ehan.downloaders.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ehan.downloaders.ui.theme.DownloadersTheme

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val highlights = listOf(
        "Tempel tautan dari TikTok, Instagram, YouTube, Facebook, X, atau Spotify.",
        "Pilih kualitas video, gambar, atau audio yang tersedia.",
        "Riwayat unduhan tersimpan di perangkat dan bisa dibuka lagi.",
        "Tema mengikuti pengaturan sistem atau bisa diatur manual.",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = "Tentang aplikasi",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Lashint Downloader membantu mengambil media dari tautan yang kamu tempel, lalu menyimpannya ke perangkat.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(24.dp))
        highlights.forEach { item ->
            Text(
                text = "• $item",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    DownloadersTheme {
        AboutScreen()
    }
}