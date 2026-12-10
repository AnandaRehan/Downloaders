package com.ehan.downloaders.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Pembuat satu ikon 24dp dengan satu path berisi.
 *
 * Warna asli ikon selalu [Color.Black]; warna tampilannya diatur oleh `Icon`
 * lewat tint. [viewport] hanya perlu diubah untuk ikon yang path-nya digambar
 * pada kanvas lebih besar (misalnya 48 untuk ikon Share).
 *
 * Menambah ikon dari generator Material Symbols
 * (`fonts.gstatic.com/render/v1/Material+Symbols+Outlined/...`):
 * 1. Buat fungsi di file kategori yang sesuai, misalnya `ActionIcons.kt`.
 * 2. Salin hanya isi blok `path(...) { ... }` ke dalam `icon(...) { ... }`.
 * 3. Daftarkan propertinya di [Icons], misalnya `val SaveAs by lazy { saveAsIcon() }`.
 * 4. Untuk varian filled, pakai `FILL=1` di URL dan akhiri nama dengan `_fill`.
 */
internal fun icon(
    name: String,
    autoMirror: Boolean = false,
    viewport: Float = 24f,
    block: PathBuilder.() -> Unit,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = viewport,
        viewportHeight = viewport,
        autoMirror = autoMirror,
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
            pathBuilder = block,
        )
    }.build()
