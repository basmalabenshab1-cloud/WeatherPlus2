package com.example.weatherplus.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core "Here with the weather" palette
val SkyMist = Color(0xFFB3DDFF)       // Soft pale sky blue
val SkyPrimary = Color(0xFF4299DF)    // Vibrant sky blue
val SunCream = Color(0xFFFFFFCC)      // Pale sun yellow
val PeachGlow = Color(0xFFFFD69E)     // Warm apricot peach
val CoralAlert = Color(0xFFFF8585)    // Coral alert red

// Supporting harmonious tones for depth, glassmorphism, and readable contrast
val SkyDeep = Color(0xFF1F6FB5)
val SkyRich = Color(0xFF2D85CE)
val SkyMid = Color(0xFF66B5F0)
val SkySoft = Color(0xFF96D1FA)
val SkyIce = Color(0xFFEAF5FF)
val ActivePillNavy = Color(0xFF164F78)
val ActivePillTeal = Color(0xFF1F638E)

val InkPrimary = Color(0xFF0E2A47)
val InkSecondary = Color(0xFF355878)
val InkMuted = Color(0xFF5A7B99)

val CoralDeep = Color(0xFFC83A3A)
val CoralSurface = Color(0xFFFFECEC)
val CoralInk = Color(0xFF7A1818)

val PeachSurface = Color(0xFFFFF3DF)
val PeachDeep = Color(0xFF7A4400)
val SunGold = Color(0xFFF6B93B)

val GlassWhite = Color(0xE0FFFFFF)
val GlassWhiteSoft = Color(0xBFFFFFFF)
val GlassWhiteOverlay = Color(0x38FFFFFF)
val GlassBorder = Color(0xA6FFFFFF)
val GlassBorderSubtle = Color(0x55FFFFFF)
val SkyDivider = Color(0x334299DF)

val RainBlue = Color(0xFF2274C5)
val CloudWhite = Color(0xFFF8FCFF)
val CloudShadow = Color(0xFFD6EAFA)

object WeatherGradients {
    val ScreenBackground: Brush = Brush.verticalGradient(
        colors = listOf(
            SkyRich,
            SkyPrimary,
            SkyMid,
            SkyMist
        )
    )

    val HeroCard: Brush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF2A81CC),
            Color(0xFF4299DF),
            Color(0xFF69B8F2)
        )
    )

    val CityBanner: Brush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF2980CA),
            Color(0xFF4BA2E6)
        )
    )

    val CityBannerWarm: Brush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF2E85CF),
            Color(0xFF59AFE9)
        )
    )

    val ActivePill: Brush = Brush.verticalGradient(
        colors = listOf(
            ActivePillTeal,
            ActivePillNavy
        )
    )

    val DrawerHeader: Brush = Brush.linearGradient(
        colors = listOf(
            SkyDeep,
            SkyPrimary,
            SkyMid
        )
    )

    val SunGlow: Brush = Brush.radialGradient(
        colors = listOf(
            SunCream,
            PeachGlow.copy(alpha = 0.72f),
            PeachGlow.copy(alpha = 0f)
        )
    )

    val SoftGlass: Brush = Brush.verticalGradient(
        colors = listOf(
            Color(0xEAFFFFFF),
            Color(0xCCF0F8FF)
        )
    )
}
