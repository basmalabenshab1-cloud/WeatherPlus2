package com.example.weatherplus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.theme.CoralAlert
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyDivider
import com.example.weatherplus.ui.theme.SkyPrimary

@Composable
fun ComparisonTemperatureChart(
    bundles: List<CityWeatherBundle>,
    modifier: Modifier = Modifier
) {
    val items = bundles.mapNotNull { b ->
        b.forecast.current?.let { c -> b.city.name to c.temperature }
    }
    if (items.isEmpty()) return

    val minVal = items.minOf { it.second }.coerceAtMost(0.0)
    val maxVal = items.maxOf { it.second }.coerceAtLeast(minVal + 1.0)
    val span = (maxVal - minVal).takeIf { it > 0.1 } ?: 1.0
    val barPalette = listOf(SkyPrimary, PeachGlow, CoralAlert)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Graphique comparatif des températures (°C)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SkyDeep
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val count = items.size
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.42f).coerceAtMost(62.dp.toPx())
                val padTop = 14.dp.toPx()
                val padBottom = 10.dp.toPx()
                val usableHeight = (size.height - padTop - padBottom).coerceAtLeast(1f)

                drawLine(
                    color = SkyDivider,
                    start = Offset(0f, size.height - padBottom),
                    end = Offset(size.width, size.height - padBottom),
                    strokeWidth = 1.5.dp.toPx()
                )

                items.forEachIndexed { idx, (_, temp) ->
                    val ratio = ((temp - minVal) / span).toFloat().coerceIn(0.10f, 1f)
                    val barHeight = usableHeight * ratio
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    val top = (size.height - padBottom) - barHeight
                    val accent = barPalette[idx % barPalette.size]

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(accent, accent.copy(alpha = 0.72f)),
                            startY = top,
                            endY = top + barHeight
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEachIndexed { idx, (name, temp) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${temp}°C",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SkyDeep
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (idx == 0) InkPrimary else InkSecondary
                        )
                    }
                }
            }
        }
    }
}
