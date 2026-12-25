package com.example.weatherplus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherplus.data.remote.DailyForecastDto
import com.example.weatherplus.data.remote.HourlyForecastDto
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.components.EmptySelectionCard
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.components.HourlyTemperatureChartCard
import com.example.weatherplus.ui.components.WeatherIllustration
import com.example.weatherplus.ui.theme.ActivePillNavy
import com.example.weatherplus.ui.theme.GlassBorder
import com.example.weatherplus.ui.theme.GlassWhiteSoft
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyIce
import com.example.weatherplus.ui.theme.SkyMist
import com.example.weatherplus.ui.theme.SunCream
import com.example.weatherplus.ui.theme.WeatherGradients

@Composable
fun HourlyScreenContent(
    bundle: CityWeatherBundle?,
    onGoToSearch: () -> Unit,
    onSwitchToDaily: () -> Unit
) {
    val hourly = bundle?.forecast?.hourly
    if (bundle == null || hourly == null || hourly.time.isEmpty() || hourly.temperatures.isEmpty()) {
        EmptySelectionCard(
            title = "Prévisions horaires indisponibles",
            message = "Sélectionnez ou recherchez d'abord une ville pour afficher le graphique et les prévisions horaires.",
            actionLabel = "Rechercher une ville",
            onAction = onGoToSearch
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ForecastSegmentedToggle(
            isDailySelected = false,
            onSelectHourly = {},
            onSelectDaily = onSwitchToDaily
        )

        ForecastCityHeader(
            cityName = bundle.city.name,
            currentTemp = bundle.forecast.current?.temperature,
            currentCode = bundle.forecast.current?.weatherCode
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            containerColor = GlassWhiteSoft,
            borderColor = GlassBorder
        ) {
            Column(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Prochaines heures",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                HourlyPillStrip(hourly = hourly, maxItems = 12)
            }
        }

        HourlyTemperatureChartCard(hourly = hourly)
    }
}

@Composable
fun DailyScreenContent(
    bundle: CityWeatherBundle?,
    onGoToSearch: () -> Unit,
    onSwitchToHourly: () -> Unit
) {
    val daily = bundle?.forecast?.daily
    if (bundle == null || daily == null || daily.time.isEmpty()) {
        EmptySelectionCard(
            title = "Prévisions journalières indisponibles",
            message = "Sélectionnez ou recherchez d'abord une ville pour consulter les prévisions sur 7 jours.",
            actionLabel = "Rechercher une ville",
            onAction = onGoToSearch
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ForecastSegmentedToggle(
            isDailySelected = true,
            onSelectHourly = onSwitchToHourly,
            onSelectDaily = {}
        )

        ForecastCityHeader(
            cityName = bundle.city.name,
            currentTemp = bundle.forecast.current?.temperature,
            currentCode = bundle.forecast.current?.weatherCode
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            containerColor = GlassWhiteSoft,
            borderColor = GlassBorder
        ) {
            Column(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Vue rapide",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                DailyPillStrip(daily = daily)
            }
        }

        DailyForecastSection(daily = daily)
    }
}

@Composable
private fun ForecastSegmentedToggle(
    isDailySelected: Boolean,
    onSelectHourly: () -> Unit,
    onSelectDaily: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (!isDailySelected) ActivePillNavy else Color.Transparent)
                    .clickable(onClick = onSelectHourly)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Horaires",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (!isDailySelected) Color.White else Color.White.copy(alpha = 0.88f)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDailySelected) ActivePillNavy else Color.Transparent)
                    .clickable(onClick = onSelectDaily)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "7 Jours",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDailySelected) Color.White else Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun ForecastCityHeader(
    cityName: String,
    currentTemp: Double?,
    currentCode: Int?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = cityName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        if (currentTemp != null) {
            val subtitle = currentCode?.let { mapWeatherCodeToDescription(it) } ?: ""
            Text(
                text = if (subtitle.isNotBlank()) "${currentTemp}°C  |  $subtitle" else "${currentTemp}°C",
                style = MaterialTheme.typography.titleMedium,
                color = SunCream
            )
        }
    }
}

@Composable
fun HourlyPillStrip(
    hourly: HourlyForecastDto,
    maxItems: Int = 12,
    onPillClick: (() -> Unit)? = null
) {
    val count = minOf(hourly.time.size, hourly.temperatures.size, maxItems)
    if (count == 0) return

    LazyRow(
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(count) { idx ->
            val rawHour = hourly.time[idx].substringAfter("T", hourly.time[idx]).take(5)
            val label = if (idx == 0) "Maint." else rawHour
            val temp = hourly.temperatures[idx]
            val precip = hourly.precipitationProbabilities.getOrNull(idx) ?: 0
            val code = hourly.weatherCodes.getOrNull(idx) ?: 0
            val isHighlighted = idx == 0

            ForecastVerticalPill(
                topLabel = label,
                tempLabel = "${temp.toInt()}°C",
                precipPercent = precip,
                weatherCode = code,
                highlighted = isHighlighted,
                onClick = onPillClick
            )
        }
    }
}

@Composable
fun DailyPillStrip(
    daily: DailyForecastDto,
    onPillClick: (() -> Unit)? = null
) {
    val count = minOf(
        daily.time.size,
        daily.maxTemperatures.size,
        daily.minTemperatures.size,
        7
    )
    if (count == 0) return

    LazyRow(
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(count) { idx ->
            val shortDay = daily.time[idx].takeLast(5) // MM-DD
            val maxT = daily.maxTemperatures[idx]
            val precip = daily.maxPrecipitationProbabilities.getOrNull(idx) ?: 0
            val code = daily.weatherCodes.getOrNull(idx) ?: 0
            val isHighlighted = idx == 0

            ForecastVerticalPill(
                topLabel = if (idx == 0) "Auj." else shortDay,
                tempLabel = "${maxT.toInt()}°C",
                precipPercent = precip,
                weatherCode = code,
                highlighted = isHighlighted,
                onClick = onPillClick
            )
        }
    }
}

@Composable
private fun ForecastVerticalPill(
    topLabel: String,
    tempLabel: String,
    precipPercent: Int,
    weatherCode: Int,
    highlighted: Boolean,
    onClick: (() -> Unit)? = null
) {
    val pillModifier = Modifier
        .width(68.dp)
        .clip(RoundedCornerShape(34.dp))
        .then(
            if (highlighted) {
                Modifier.background(WeatherGradients.ActivePill)
            } else {
                Modifier.background(SkyIce)
            }
        )
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )

    Surface(
        modifier = pillModifier,
        shape = RoundedCornerShape(34.dp),
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (highlighted) Color.White.copy(alpha = 0.35f) else SkyMist
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = topLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
                color = if (highlighted) Color.White else InkPrimary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            WeatherIllustration(
                weatherCode = weatherCode,
                modifier = Modifier.size(34.dp),
                showRays = false
            )
            Text(
                text = "$precipPercent%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) SunCream else SkyDeep
            )
            Text(
                text = tempLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) Color.White else InkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DailyForecastSection(daily: DailyForecastDto) {
    val count = minOf(
        daily.time.size,
        daily.maxTemperatures.size,
        daily.minTemperatures.size,
        7
    )
    if (count == 0) return

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Prévisions détaillées (${count} jours)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (idx in 0 until count) {
                val dayLabel = daily.time[idx]
                val minT = daily.minTemperatures[idx]
                val maxT = daily.maxTemperatures[idx]
                val precipMax = daily.maxPrecipitationProbabilities.getOrNull(idx) ?: 0
                val code = daily.weatherCodes.getOrNull(idx) ?: 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (idx == 0) SkyDeep else Color.White.copy(alpha = 0.85f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (idx == 0) Color.White.copy(alpha = 0.35f) else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1.4f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WeatherIllustration(
                                weatherCode = code,
                                modifier = Modifier.size(36.dp),
                                showRays = false
                            )
                            Column {
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idx == 0) Color.White else InkPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = mapWeatherCodeToDescription(code),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (idx == 0) SunCream else InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (idx == 0) Color.White.copy(alpha = 0.2f) else SkyMist.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = "$precipMax%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (idx == 0) SunCream else SkyDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "${minT}° / ${maxT}°",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (idx == 0) Color.White else SkyDeep,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
