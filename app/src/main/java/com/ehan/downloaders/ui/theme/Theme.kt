package com.ehan.downloaders.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

enum class ThemeMode(
    val label: String
) {
    SYSTEM("System default"),
    DARK("Dark"),
    LIGHT("Light")
}

private val DarkColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = OnAccentDark,
    secondary = AccentDark,
    onSecondary = OnAccentDark,
    tertiary = AccentDark,
    onTertiary = OnAccentDark,
    background = CanvasDark,
    onBackground = TextDark,
    surface = SurfaceDark,
    onSurface = TextDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = MutedDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceRaisedDark,
    surfaceContainerHigh = SurfaceRaisedDark,
    surfaceContainerHighest = SurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineSoftDark,
    error = ErrorDark,
    onError = OnErrorDark
)

private val LightColorScheme = lightColorScheme(
    primary = AccentLight,
    onPrimary = OnAccentLight,
    secondary = AccentLight,
    onSecondary = OnAccentLight,
    tertiary = AccentLight,
    onTertiary = OnAccentLight,
    background = CanvasLight,
    onBackground = TextLight,
    surface = SurfaceLight,
    onSurface = TextLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = MutedLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceRaisedLight,
    surfaceContainerHigh = SurfaceRaisedLight,
    surfaceContainerHighest = SurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineSoftLight,
    error = ErrorLight,
    onError = OnErrorLight
)

@Composable
fun DownloadersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
