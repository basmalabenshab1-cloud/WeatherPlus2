package com.example.weatherplus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.remote.HourlyForecastDto
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.theme.CoralAlert
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyDivider
import com.example.weatherplus.ui.theme.SkyMist
import com.example.weatherplus.ui.theme.SkyPrimary
import com.example.weatherplus.ui.theme.SunCream

@Composable
fun CircularGaugeRing(
    progress: Float,
    centerLabel: String,
    ringColor: Color = SkyPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(84.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 9.dp.toPx()
            val inset = strokeW / 2f
            val arcSize = Size(size.width - strokeW, size.height - strokeW)
            drawArc(
                color = SkyMist.copy(alpha = 0.65f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(ringColor, SkyDeep, ringColor)
                ),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
        Text(
            text = centerLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = SkyDeep
        )
    }
}

@Composable
fun HourlyTemperatureChartCard(
    hourly: HourlyForecastDto,
    modifier: Modifier = Modifier
) {
    val count = minOf(hourly.time.size, hourly.temperatures.size, 12)
    if (count < 2) return

    val times = hourly.time.take(count).map { it.substringAfter("T", it).take(5) }
    val temps = hourly.temperatures.take(count)
    val minTemp = temps.minOrNull() ?: 0.0
    val maxTemp = temps.maxOrNull() ?: 1.0
    val span = (maxTemp - minTemp).takeIf { it > 0.1 } ?: 1.0

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Courbe températures (12h)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = "Min ${minTemp}° • Max ${maxTemp}°",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SkyDeep
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val padX = 14.dp.toPx()
                val padY = 16.dp.toPx()
                val chartW = (size.width - 2 * padX).coerceAtLeast(1f)
                val chartH = (size.height - 2 * padY).coerceAtLeast(1f)

                for (i in 0..2) {
                    val y = padY + (chartH * i / 2f)
                    drawLine(
                        color = SkyDivider,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val points = temps.mapIndexed { index, temp ->
                    val x = padX + (chartW * index / (count - 1).coerceAtLeast(1))
                    val ratio = ((temp - minTemp) / span).toFloat().coerceIn(0f, 1f)
                    val y = padY + chartH * (1f - ratio)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    points.forEachIndexed { idx, pt ->
                        if (idx == 0) {
                            moveTo(pt.x, pt.y)
                        } else {
                            val prev = points[idx - 1]
                            val cx = (prev.x + pt.x) / 2f
                            cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                        }
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, padY + chartH)
                    lineTo(points.first().x, padY + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            SkyPrimary.copy(alpha = 0.35f),
                            SkyMist.copy(alpha = 0.05f)
                        ),
                        startY = padY,
                        endY = padY + chartH
                    )
                )

                drawPath(
                    path = linePath,
                    color = SkyDeep,
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )

                points.forEachIndexed { index, pt ->
                    drawCircle(
                        color = if (index == 0) PeachGlow else SkyDeep,
                        radius = if (index == 0) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = if (index == 0) SunCream else Color.White,
                        radius = if (index == 0) 3.dp.toPx() else 2.2.dp.toPx(),
                        center = pt
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                times.forEachIndexed { idx, label ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${temps[idx]}°",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SkyDeep
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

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
