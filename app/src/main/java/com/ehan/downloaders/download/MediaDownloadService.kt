package com.ehan.downloaders.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ehan.downloaders.MainActivity
import com.ehan.downloaders.R
import com.ehan.downloaders.util.Format
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Menjaga proses unduhan tetap berjalan saat aplikasi di latar belakang.
 * Notifikasi yang tampil hanyalah ringkasan progres; detail lengkap ada
 * di tab Unduhan dalam aplikasi.
 */
class MediaDownloadService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        DownloadEngine.attach(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification(DownloadEngine.downloads.value))

        scope.launch {
            DownloadEngine.downloads.collectLatest { tasks ->
                val active = tasks.filter { it.isActive }
                if (active.isEmpty()) {
                    releaseWakeLock()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                } else {
                    acquireWakeLock()
                    val manager = getSystemService(NotificationManager::class.java)
                    manager?.notify(NOTIFICATION_ID, buildNotification(tasks))
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY

    override fun onDestroy() {
        scope.cancel()
        releaseWakeLock()
        super.onDestroy()
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        runCatching {
            val powerManager = getSystemService(PowerManager::class.java) ?: return
            wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "Downloaders:inapp-download",
            ).apply {
                setReferenceCounted(false)
                acquire()
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    private fun buildNotification(tasks: List<InAppDownload>): Notification {
        val active = tasks.filter { it.isActive }
        val current = active.firstOrNull { it.status == InAppDownloadStatus.DOWNLOADING }
            ?: active.firstOrNull()

        val knownTotal = active.sumOf { if (it.totalBytes > 0) it.totalBytes else 0L }
        val downloaded = active.sumOf { it.bytesDownloaded }
        val hasKnownTotal = active.any { it.totalBytes > 0 }
        val percent = if (knownTotal > 0) {
            ((downloaded.toDouble() / knownTotal.toDouble()) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        val title = when {
            active.size > 1 -> "Mengunduh ${active.size} media"
            current != null -> "Mengunduh: ${current.title}"
            else -> "Unduhan selesai"
        }
        val detail = when {
            active.isEmpty() -> "Semua unduhan selesai"
            hasKnownTotal -> "$percent% · ${Format.fileSize(downloaded)} / ${Format.fileSize(knownTotal)}"
            current != null -> "${Format.fileSize(current.bytesDownloaded)} · ${current.speedLabel()}"
            else -> "Menyiapkan unduhan…"
        }

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(detail)
            .setSmallIcon(R.drawable.ic_popup_notification)
            .setColor(ContextCompat.getColor(this, R.color.ic_launcher_background))
            .setContentIntent(openApp)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setOngoing(active.isNotEmpty())
            .setSilent(true)
            .apply {
                if (active.isNotEmpty()) {
                    if (hasKnownTotal) {
                        setProgress(100, percent, false)
                    } else {
                        setProgress(0, 0, true)
                    }
                }
            }
            .build()
    }

    private fun InAppDownload.speedLabel(): String = when {
        speedBytesPerSec > 0 -> "${Format.fileSize(speedBytesPerSec)}/s"
        status == InAppDownloadStatus.QUEUED -> "Menunggu antrean"
        else -> "Mengunduh…"
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Unduhan Aplikasi",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Progres unduhan media yang dikelola langsung oleh aplikasi"
                setShowBadge(false)
                setSound(null, null)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "channel_inapp_downloads"
        const val NOTIFICATION_ID = 2002

        fun start(context: Context) {
            val intent = Intent(context, MediaDownloadService::class.java)
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, MediaDownloadService::class.java)) }
        }
    }
}
