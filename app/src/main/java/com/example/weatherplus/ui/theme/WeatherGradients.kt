package com.example.weatherplus.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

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
