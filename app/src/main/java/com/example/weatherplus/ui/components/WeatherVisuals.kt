package com.example.weatherplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.weatherplus.ui.theme.CloudShadow
import com.example.weatherplus.ui.theme.CloudWhite
import com.example.weatherplus.ui.theme.GlassBorder
import com.example.weatherplus.ui.theme.GlassWhite
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.RainBlue
import com.example.weatherplus.ui.theme.SkyPrimary
import com.example.weatherplus.ui.theme.SunCream
import com.example.weatherplus.ui.theme.SunGold
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = GlassWhite,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    val border = BorderStroke(borderWidth, borderColor)
    val cardElevation = CardDefaults.cardElevation(defaultElevation = elevation)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = cardElevation,
            content = content
        )
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = cardElevation,
            content = content
        )
    }
}

@Composable
fun WeatherIllustration(
    weatherCode: Int,
    modifier: Modifier = Modifier,
    showRays: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)

        val isClear = weatherCode == 0
        val isPartlyCloudy = weatherCode == 1 || weatherCode == 2
        val isFog = weatherCode == 45 || weatherCode == 48
        val isRain = weatherCode in 51..67 || weatherCode in 80..82
        val isSnow = weatherCode in 71..77 || weatherCode == 85 || weatherCode == 86
        val isStorm = weatherCode == 95 || weatherCode == 96 || weatherCode == 99

        if (isClear || isPartlyCloudy) {
            val sunCenter = if (isClear) {
                Offset(w * 0.5f, h * 0.5f)
            } else {
                Offset(w * 0.62f, h * 0.36f)
            }
            val sunRadius = if (isClear) unit * 0.27f else unit * 0.21f

            // Soft warm glow halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SunCream.copy(alpha = 0.85f),
                        PeachGlow.copy(alpha = 0.38f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunRadius * 2.15f
                ),
                radius = sunRadius * 2.15f,
                center = sunCenter
            )

            // Sun rays
            if (showRays) {
                val rayCount = 8
                val inner = sunRadius * 1.24f
                val outer = sunRadius * 1.54f
                for (i in 0 until rayCount) {
                    val angle = Math.toRadians((i * 360.0 / rayCount) - 18.0)
                    val start = Offset(
                        x = sunCenter.x + (cos(angle) * inner).toFloat(),
                        y = sunCenter.y + (sin(angle) * inner).toFloat()
                    )
                    val end = Offset(
                        x = sunCenter.x + (cos(angle) * outer).toFloat(),
                        y = sunCenter.y + (sin(angle) * outer).toFloat()
                    )
                    drawLine(
                        color = SunCream,
                        start = start,
                        end = end,
                        strokeWidth = (unit * 0.048f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Sun sphere with 3D-style highlight gradient
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunCream, SunGold, Color(0xFFF39C12)),
                    center = Offset(sunCenter.x - sunRadius * 0.25f, sunCenter.y - sunRadius * 0.28f),
                    radius = sunRadius * 1.45f
                ),
                radius = sunRadius,
                center = sunCenter
            )
        }

        if (!isClear) {
            val cloudTopColor = when {
                isStorm -> Color(0xFFD2E2F2)
                isRain -> Color(0xFFEAF3FC)
                else -> CloudWhite
            }
            val cloudBottomColor = when {
                isStorm -> Color(0xFF8AA8C7)
                isRain -> Color(0xFFB5D2EC)
                else -> CloudShadow
            }

            val baseY = when {
                isRain || isSnow || isStorm -> h * 0.56f
                isFog -> h * 0.50f
                else -> h * 0.65f
            }
            val cloudCenterX = if (isPartlyCloudy) w * 0.44f else w * 0.50f
            val puffScale = if (isPartlyCloudy) 0.90f else 1.0f

            // Subtle cloud drop shadow
            drawRoundRect(
                color = Color(0x28164F78),
                topLeft = Offset(cloudCenterX - unit * 0.34f * puffScale, baseY - unit * 0.02f),
                size = Size(unit * 0.68f * puffScale, unit * 0.14f * puffScale),
                cornerRadius = CornerRadius(unit * 0.09f, unit * 0.09f)
            )

            // Main fluffy cloud base
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(cloudTopColor, cloudBottomColor),
                    startY = baseY - unit * 0.22f * puffScale,
                    endY = baseY + unit * 0.10f * puffScale
                ),
                topLeft = Offset(cloudCenterX - unit * 0.34f * puffScale, baseY - unit * 0.14f * puffScale),
                size = Size(unit * 0.68f * puffScale, unit * 0.24f * puffScale),
                cornerRadius = CornerRadius(unit * 0.14f, unit * 0.14f)
            )

            // Left puff
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(cloudTopColor, cloudBottomColor),
                    center = Offset(cloudCenterX - unit * 0.18f * puffScale, baseY - unit * 0.16f * puffScale),
                    radius = unit * 0.22f * puffScale
                ),
                radius = unit * 0.155f * puffScale,
                center = Offset(cloudCenterX - unit * 0.16f * puffScale, baseY - unit * 0.11f * puffScale)
            )

            // Center large puff
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, cloudTopColor, cloudBottomColor),
                    center = Offset(cloudCenterX - unit * 0.02f * puffScale, baseY - unit * 0.28f * puffScale),
                    radius = unit * 0.30f * puffScale
                ),
                radius = unit * 0.205f * puffScale,
                center = Offset(cloudCenterX + unit * 0.01f * puffScale, baseY - unit * 0.19f * puffScale)
            )

            // Right puff
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(cloudTopColor, cloudBottomColor),
                    center = Offset(cloudCenterX + unit * 0.18f * puffScale, baseY - unit * 0.15f * puffScale),
                    radius = unit * 0.22f * puffScale
                ),
                radius = unit * 0.14f * puffScale,
                center = Offset(cloudCenterX + unit * 0.19f * puffScale, baseY - unit * 0.10f * puffScale)
            )

            // Precipitation details
            when {
                isStorm -> {
                    val bolt = Path().apply {
                        moveTo(w * 0.54f, baseY + unit * 0.06f)
                        lineTo(w * 0.43f, baseY + unit * 0.26f)
                        lineTo(w * 0.52f, baseY + unit * 0.26f)
                        lineTo(w * 0.45f, baseY + unit * 0.43f)
                        lineTo(w * 0.62f, baseY + unit * 0.20f)
                        lineTo(w * 0.52f, baseY + unit * 0.20f)
                        close()
                    }
                    drawPath(path = bolt, color = SunGold)
                    drawLine(
                        color = SkyPrimary,
                        start = Offset(w * 0.34f, baseY + unit * 0.17f),
                        end = Offset(w * 0.29f, baseY + unit * 0.29f),
                        strokeWidth = (unit * 0.042f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = RainBlue,
                        start = Offset(w * 0.69f, baseY + unit * 0.17f),
                        end = Offset(w * 0.64f, baseY + unit * 0.29f),
                        strokeWidth = (unit * 0.042f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round
                    )
                }

                isRain -> {
                    val dropPositions = listOf(0.34f, 0.50f, 0.66f)
                    dropPositions.forEachIndexed { idx, xRatio ->
                        val offsetDrop = if (idx == 1) unit * 0.07f else 0f
                        drawLine(
                            color = if (idx % 2 == 0) RainBlue else SkyPrimary,
                            start = Offset(w * xRatio, baseY + unit * 0.15f + offsetDrop),
                            end = Offset(w * xRatio - unit * 0.045f, baseY + unit * 0.28f + offsetDrop),
                            strokeWidth = (unit * 0.045f).coerceAtLeast(2f),
                            cap = StrokeCap.Round
                        )
                    }
                }

                isSnow -> {
                    val flakes = listOf(
                        Offset(w * 0.35f, baseY + unit * 0.19f),
                        Offset(w * 0.50f, baseY + unit * 0.27f),
                        Offset(w * 0.65f, baseY + unit * 0.19f),
                        Offset(w * 0.42f, baseY + unit * 0.34f),
                        Offset(w * 0.59f, baseY + unit * 0.34f)
                    )
                    flakes.forEach { pos ->
                        drawCircle(
                            color = Color.White,
                            radius = (unit * 0.036f).coerceAtLeast(1.8f),
                            center = pos
                        )
                    }
                }

                isFog -> {
                    listOf(0.18f, 0.29f, 0.40f).forEachIndexed { idx, dy ->
                        val half = if (idx == 1) 0.26f else 0.32f
                        drawLine(
                            color = CloudWhite.copy(alpha = 0.85f),
                            start = Offset(w * (0.5f - half), baseY + unit * dy),
                            end = Offset(w * (0.5f + half), baseY + unit * dy),
                            strokeWidth = (unit * 0.052f).coerceAtLeast(2.2f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
