package com.example.weatherplus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.SunCream
import com.example.weatherplus.ui.theme.WeatherGradients

@Composable
fun SkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WeatherGradients.ScreenBackground)
    ) {
        // Decorative airy glow & soft translucent cloud ambiance
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SunCream.copy(alpha = 0.28f),
                        PeachGlow.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.88f, size.height * 0.08f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.08f, size.height * 0.92f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.width * 0.36f,
                center = Offset(size.width * 0.92f, size.height * 0.86f)
            )
        }
        content()
    }
}
