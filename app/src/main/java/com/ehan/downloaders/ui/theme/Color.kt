package com.ehan.downloaders.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppPalette(
    val key: String,
    val displayName: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewTertiary: Color
) {
    INDIGO(
        key = "Indigo",
        displayName = "Aurora Violet",
        previewPrimary = Color(0xFF4F46E5),
        previewSecondary = Color(0xFFEC4899),
        previewTertiary = Color(0xFF06B6D4)
    ),
    EMERALD(
        key = "Emerald",
        displayName = "Emerald Cyber",
        previewPrimary = Color(0xFF059669),
        previewSecondary = Color(0xFF0EA5E9),
        previewTertiary = Color(0xFFF59E0B)
    ),
    OCEAN(
        key = "Ocean",
        displayName = "Oceanic Neon",
        previewPrimary = Color(0xFF0284C7),
        previewSecondary = Color(0xFF6366F1),
        previewTertiary = Color(0xFF14B8A6)
    ),
    SUNSET(
        key = "Sunset",
        displayName = "Sunset Blaze",
        previewPrimary = Color(0xFFE11D48),
        previewSecondary = Color(0xFFF97316),
        previewTertiary = Color(0xFF8B5CF6)
    ),
    CYBER(
        key = "Cyber",
        displayName = "Neon Magenta",
        previewPrimary = Color(0xFF9333EA),
        previewSecondary = Color(0xFFEC4899),
        previewTertiary = Color(0xFFEAB308)
    );

    companion object {
        fun fromKey(key: String): AppPalette {
            return entries.find { it.key.equals(key, ignoreCase = true) } ?: INDIGO
        }
    }
}

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

// Professional Polish Palette (Sage / Organic Warm Minimalist)
val PrimaryLight = Color(0xFF386A20)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFE8F3D6)
val OnPrimaryContainerLight = Color(0xFF072100)

val SecondaryLight = Color(0xFF55624C)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFD9E7CB)
val OnSecondaryContainerLight = Color(0xFF131F0D)

val TertiaryLight = Color(0xFF19686A)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFA8EFF0)
val OnTertiaryContainerLight = Color(0xFF002021)

val BackgroundLight = Color(0xFFFDFDF5)
val OnBackgroundLight = Color(0xFF1A1C18)

val SurfaceLight = Color(0xFFFDFDF5)
val OnSurfaceLight = Color(0xFF1A1C18)
val SurfaceVariantLight = Color(0xFFE1E4D5)
val OnSurfaceVariantLight = Color(0xFF43493E)

val OutlineLight = Color(0xFF74796D)
val OutlineVariantLight = Color(0xFFC5C8BA)

// Dark Theme Professional Polish Palette
val PrimaryDark = Color(0xFF9CD67D)
val OnPrimaryDark = Color(0xFF0F3900)
val PrimaryContainerDark = Color(0xFF21510B)
val OnPrimaryContainerDark = Color(0xFFB8F396)

val SecondaryDark = Color(0xFFBDCBB0)
val OnSecondaryDark = Color(0xFF283421)
val SecondaryContainerDark = Color(0xFF3E4A36)
val OnSecondaryContainerDark = Color(0xFFD9E7CB)

val TertiaryDark = Color(0xFF8CE3E4)
val OnTertiaryDark = Color(0xFF003738)
val TertiaryContainerDark = Color(0xFF004F50)
val OnTertiaryContainerDark = Color(0xFFA8EFF0)

val BackgroundDark = Color(0xFF12140E)
val OnBackgroundDark = Color(0xFFE2E3DC)

val SurfaceDark = Color(0xFF12140E)
val OnSurfaceDark = Color(0xFFE2E3DC)
val SurfaceVariantDark = Color(0xFF43493E)
val OnSurfaceVariantDark = Color(0xFFC5C8BA)

val OutlineDark = Color(0xFF8E9285)
val OutlineVariantDark = Color(0xFF43493E)

val Bg = Color(0xFF060A13)
val BgSoft = Color(0xFF0A1120)
val CardBg = Color(0xFF0D1526)
val InputBg = Color(0xFF0B1324)

val TextPrimary = Color(0xFFEAF1FF)
val TextMuted = Color(0xFF8B9AB5)
val Placeholder = Color(0xFF5B6B86)

val Accent = Color(0xFF5EEAD4)
val Accent2 = Color(0xFF818CF8)
val Danger = Color(0xFFF87171)
val Warning = Color(0xFFFBBF24)
val DarkInk = Color(0xFF04121A)

val Border = Color(0x17FFFFFF) // rgba(255,255,255,.09)
val BorderStrong = Color(0x2BFFFFFF) // rgba(255,255,255,.17)

// Warna platform (sama seperti providers.js)
val TikTokColor = Color(0xFF22D3EE)
val InstagramColor = Color(0xFFE1306C)
val YouTubeColor = Color(0xFFF87171)
val FacebookColor = Color(0xFF60A5FA)
val XColor = Color(0xFFE2E8F0)
val SpotifyColor = Color(0xFF22C55E)