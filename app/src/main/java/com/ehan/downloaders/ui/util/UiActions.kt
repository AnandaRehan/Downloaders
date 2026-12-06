package com.ehan.downloaders.ui.util

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import com.ehan.downloaders.model.DurationToast
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.UiEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun copyToClipboard(
    scope: CoroutineScope,
    clipboard: Clipboard,
    text: String,
    notify: (UiEvent) -> Unit,
    onBusyChange: (Boolean) -> Unit,
    message: String = "Copied",
    cooldownMs: Long = 1500L,
) {
    onBusyChange(true)
    scope.launch {
        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("label", text)))
        notify(UiEvent(message = message, type = ToastType.SUCCESS, duration = DurationToast.Millis(2000L)))
        delay(cooldownMs)
        onBusyChange(false)
    }
}

fun runWithCooldown(
    scope: CoroutineScope,
    onBusyChange: (Boolean) -> Unit,
    cooldownMs: Long = 1500L,
    block: suspend () -> Unit,
) {
    onBusyChange(true)
    scope.launch {
        block()
        delay(cooldownMs)
        onBusyChange(false)
    }
}
