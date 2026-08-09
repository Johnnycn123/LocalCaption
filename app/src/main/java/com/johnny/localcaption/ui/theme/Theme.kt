package com.johnny.localcaption.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    background = HighContrastBackground,
    surface = HighContrastSurface,
    surfaceVariant = SecondarySurface,
    secondaryContainer = SecondarySurface,
    primaryContainer = Color(0xFFD8E2FF),
    onPrimaryContainer = Color(0xFF001A41),
    onPrimary = HighContrastBackground,
    onBackground = HighContrastText,
    onSurface = HighContrastText,
    onSurfaceVariant = HighContrastText,
    error = ErrorRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryBlue,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    secondaryContainer = DarkSurfaceVariant,
    primaryContainer = Color(0xFF164690),
    onPrimary = DarkBackground,
    onPrimaryContainer = DarkText,
    onBackground = DarkText,
    onSurface = DarkText,
    onSurfaceVariant = DarkSecondaryText,
    error = DarkErrorRed,
)

@Composable
fun LocalCaptionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        content = content,
    )
}
