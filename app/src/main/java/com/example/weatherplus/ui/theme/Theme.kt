package com.example.weatherplus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val WeatherPlusColorScheme = lightColorScheme(
    primary = SkyDeep,
    onPrimary = Color.White,
    primaryContainer = SkyMist,
    onPrimaryContainer = InkPrimary,
    secondary = SkyPrimary,
    onSecondary = Color.White,
    secondaryContainer = SkyIce,
    onSecondaryContainer = InkPrimary,
    tertiary = PeachGlow,
    onTertiary = PeachDeep,
    tertiaryContainer = PeachSurface,
    onTertiaryContainer = PeachDeep,
    background = SkyMist,
    onBackground = InkPrimary,
    surface = GlassWhite,
    onSurface = InkPrimary,
    surfaceVariant = SkyIce,
    onSurfaceVariant = InkSecondary,
    outline = SkyPrimary.copy(alpha = 0.45f),
    outlineVariant = SkyDivider,
    error = CoralDeep,
    onError = Color.White,
    errorContainer = CoralSurface,
    onErrorContainer = CoralInk
)

@Composable
fun WeatherPlusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WeatherPlusColorScheme,
        typography = WeatherPlusTypography,
        content = content
    )
}
