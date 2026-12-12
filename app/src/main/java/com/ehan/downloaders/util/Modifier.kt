package com.ehan.downloaders.util

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics

fun Modifier.hideIf(
    hidden: Boolean,
    block: Modifier.() -> Modifier = { this }
): Modifier = if (hidden) {
    this
        .alpha(0f)
        .pointerInput(Unit) { detectTapGestures { /* konsumsi */ } }
        .clearAndSetSemantics { }
        .then(block())
} else {
    this
}