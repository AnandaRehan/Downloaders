package com.ehan.downloaders.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/**
 * Receiver untuk menangani tombol aksi cepat dari notifikasi persisten
 * Floating Downloader (Deteksi & Download, atau Nonaktifkan).
 */
class FloatingActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            FloatingDownloaderService.ACTION_DETECT_CLIPBOARD -> {
                val serviceIntent = Intent(context, FloatingDownloaderService::class.java).apply {
                    this.action = FloatingDownloaderService.ACTION_DETECT_CLIPBOARD
                }
                // startForegroundService agar tidak kena batasan background service di Android 8+.
                ContextCompat.startForegroundService(context, serviceIntent)
            }
            FloatingDownloaderService.ACTION_STOP_SERVICE -> {
                val serviceIntent = Intent(context, FloatingDownloaderService::class.java).apply {
                    this.action = FloatingDownloaderService.ACTION_STOP_SERVICE
                }
                ContextCompat.startForegroundService(context, serviceIntent)
            }
        }
    }
}
