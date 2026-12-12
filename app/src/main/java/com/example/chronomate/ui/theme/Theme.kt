package com.example.chronomate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    primaryContainer = AccentTint,
    onPrimaryContainer = Accent,
    secondary = Accent,
    onSecondary = OnAccent,
    secondaryContainer = AccentTint,
    onSecondaryContainer = Accent,
    background = Bg,
    onBackground = TextDark,
    surface = CardDark,
    onSurface = TextDark,
    surfaceVariant = CardDarkHigh,
    onSurfaceVariant = Muted,
    surfaceTint = CardDark,
    surfaceContainerLowest = Bg,
    surfaceContainerLow = CardDark,
    surfaceContainer = CardDark,
    surfaceContainerHigh = CardDark,
    surfaceContainerHighest = CardDarkHigh,
    error = Danger,
    onError = Color.White,
    outline = Muted,
    outlineVariant = Line,
)

private val LightColorScheme = lightColorScheme(
    primary = AccentLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF2DC),
    onPrimaryContainer = Color(0xFF0E3311),
    secondary = AccentLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF2DC),
    onSecondaryContainer = Color(0xFF0E3311),
    background = Color(0xFFF6F6F4),
    onBackground = Color(0xFF1A1C20),
    surface = Color.White,
    onSurface = Color(0xFF1A1C20),
    surfaceVariant = Color(0xFFECECE8),
    onSurfaceVariant = Color(0xFF5A626C),
    surfaceTint = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFECECE8),
    error = DangerLight,
    outline = Color(0xFF7A828C),
    outlineVariant = Color(0xFFD9DADD),
)

@Composable
fun ChronoMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
