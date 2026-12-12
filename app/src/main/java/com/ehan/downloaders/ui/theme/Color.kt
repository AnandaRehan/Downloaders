package com.ehan.downloaders.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Palet sengaja dibatasi: netral hangat + satu aksen hijau sage + satu warna error.
 * Tidak ada gradient neon atau glow agar tampilannya tidak terlihat generik.
 */
enum class AppPalette(
    val key: String,
    val displayName: String,
    val primaryButton: Color,
    val onPrimaryButton: Color,
    val primaryButtonDisabled: Color,
    val cardBackground: Color,
    val cardBackgroundAlt: Color,
    val iconActive: Color,
    val iconInactive: Color,
    val textMain: Color,
    val textMuted: Color,
    val borderSoft: Color,
    val borderHard: Color,
    val errorMain: Color,
    val onErrorMain: Color,
) {
    DARK(
        key = "dark",
        displayName = "Dark theme",
        primaryButton = AccentDark,
        onPrimaryButton = OnAccentDark,
        primaryButtonDisabled = SurfaceVariantDark,
        cardBackground = SurfaceRaisedDark,
        cardBackgroundAlt = SurfaceDark,
        iconActive = AccentDark,
        iconInactive = MutedDark,
        textMain = TextDark,
        textMuted = MutedDark,
        borderSoft = OutlineSoftDark,
        borderHard = OutlineDark,
        errorMain = ErrorDark,
        onErrorMain = OnErrorDark,
    ),
    LIGHT(
        key = "light",
        displayName = "Light theme",
        primaryButton = AccentLight,
        onPrimaryButton = OnAccentLight,
        primaryButtonDisabled = SurfaceVariantLight,
        cardBackground = SurfaceRaisedLight,
        cardBackgroundAlt = SurfaceLight,
        iconActive = AccentLight,
        iconInactive = MutedLight,
        textMain = TextLight,
        textMuted = MutedLight,
        borderSoft = OutlineSoftLight,
        borderHard = OutlineLight,
        errorMain = ErrorLight,
        onErrorMain = OnErrorLight,
    );

    companion object {
        fun fromKey(key: String): AppPalette {
            return entries.find { it.key.equals(key, ignoreCase = true) } ?: LIGHT
        }

        @Composable
        fun auto(): AppPalette = if (isSystemInDarkTheme()) DARK else LIGHT

        @Composable
        fun current(): AppPalette = LocalAppPalette.current
    }
}

// Tema gelap
val CanvasDark = Color(0xFF101311)
val SurfaceDark = Color(0xFF171B18)
val SurfaceVariantDark = Color(0xFF222822)
val SurfaceRaisedDark = Color(0xFF1D231E)
val TextDark = Color(0xFFE7EAE4)
val MutedDark = Color(0xFF9AA29A)
val OutlineDark = Color(0xFF414A41)
val OutlineSoftDark = Color(0xFF2C342D)
val AccentDark = Color(0xFF93B48C)
val OnAccentDark = Color(0xFF142016)
val ErrorDark = Color(0xFFD08C82)
val OnErrorDark = Color(0xFF2A1310)
val PrimaryContainerDark = Color(0xFF2B3A2B)
val OnPrimaryContainerDark = Color(0xFFE7EAE4)
val SecondaryContainerDark = Color(0xFF2B3A2B)
val OnSecondaryContainerDark = Color(0xFFE7EAE4)
val TertiaryContainerDark = Color(0xFF263226)
val OnTertiaryContainerDark = Color(0xFFE7EAE4)

// Tema terang
val CanvasLight = Color(0xFFF6F6F1)
val SurfaceLight = Color(0xFFFBFBF8)
val SurfaceVariantLight = Color(0xFFECEEE7)
val SurfaceRaisedLight = Color(0xFFF1F3ED)
val TextLight = Color(0xFF1E241E)
val MutedLight = Color(0xFF5E665E)
val OutlineLight = Color(0xFFC9D0C6)
val OutlineSoftLight = Color(0xFFDDE2DA)
val AccentLight = Color(0xFF456F45)
val OnAccentLight = Color(0xFFFFFFFF)
val ErrorLight = Color(0xFF9B4B43)
val OnErrorLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFDDE8DA)
val OnPrimaryContainerLight = Color(0xFF1B2C1B)
val SecondaryContainerLight = Color(0xFFE4EDE1)
val OnSecondaryContainerLight = Color(0xFF1B2C1B)
val TertiaryContainerLight = Color(0xFFECEEE7)
val OnTertiaryContainerLight = Color(0xFF1E241E)
