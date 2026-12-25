package com.example.weatherplus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.model.AppScreen
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.components.HeroWeatherDisplay
import com.example.weatherplus.ui.components.HourlyTemperatureChartCard
import com.example.weatherplus.ui.components.StatBadgeCard
import com.example.weatherplus.ui.components.WeatherIllustration
import com.example.weatherplus.ui.theme.CoralAlert
import com.example.weatherplus.ui.theme.GlassBorder
import com.example.weatherplus.ui.theme.GlassWhiteSoft
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyMist
import com.example.weatherplus.ui.theme.SkyPrimary
import com.example.weatherplus.ui.theme.SunCream

@Composable
fun DashboardScreenContent(
    bundle: CityWeatherBundle?,
    favoritesCount: Int,
    historyCount: Int,
    alertsCount: Int,
    recentCount: Int,
    onOpenSearch: () -> Unit,
    onGpsClick: () -> Unit,
    onLoadCity: (String) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    var previewDaily by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (bundle != null) {
            HeroWeatherDisplay(bundle = bundle)

            // Screenshot-inspired forecast sheet with Hourly / 7 Days toggle and vertical pill strip
            val hourly = bundle.forecast.hourly
            val daily = bundle.forecast.daily
            if ((hourly != null && hourly.time.isNotEmpty()) || (daily != null && daily.time.isNotEmpty())) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    containerColor = GlassWhiteSoft,
                    borderColor = GlassBorder
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top subtle sheet handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SkyPrimary.copy(alpha = 0.35f))
                        )

                        // Toggle tabs: Horaires | 7 Jours
                        ForecastModeHeader(
                            showDaily = previewDaily,
                            onSelectHourly = { previewDaily = false },
                            onSelectDaily = { previewDaily = true }
                        )

                        if (!previewDaily && hourly != null && hourly.time.isNotEmpty()) {
                            HourlyPillStrip(
                                hourly = hourly,
                                maxItems = 12,
                                onPillClick = { onNavigate(AppScreen.HOURLY) }
                            )
                        } else if (daily != null && daily.time.isNotEmpty()) {
                            DailyPillStrip(
                                daily = daily,
                                onPillClick = { onNavigate(AppScreen.DAILY) }
                            )
                        }
                    }
                }
            }

            bundle.forecast.hourly?.let { hourly ->
                if (hourly.time.isNotEmpty() && hourly.temperatures.isNotEmpty()) {
                    HourlyTemperatureChartCard(hourly = hourly)
                }
            }
        } else {
            // Welcome hero card when no city is loaded yet
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WeatherIllustration(
                        weatherCode = 1,
                        modifier = Modifier.size(120.dp)
                    )
                    Text(
                        text = "Aperçu météo rapide",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SkyDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Charge une ville ou utilise le GPS pour afficher la météo en direct, les prévisions et les graphiques.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onLoadCity("El Jadida") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("El Jadida", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onLoadCity("Casablanca") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, SkyPrimary)
                        ) {
                            Text("Casablanca", color = SkyDeep, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Clean primary quick action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenSearch,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkyDeep,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rechercher", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            Surface(
                onClick = onGpsClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = SunCream,
                border = BorderStroke(1.dp, PeachGlow)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GPS",
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Interactive KPI stat cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBadgeCard(
                title = "Favoris",
                value = favoritesCount.toString(),
                accent = SkyPrimary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppScreen.FAVORITES) }
            )
            StatBadgeCard(
                title = "Historique",
                value = historyCount.toString(),
                accent = SkyMist,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppScreen.HISTORY) }
            )
            StatBadgeCard(
                title = "Alertes",
                value = alertsCount.toString(),
                accent = CoralAlert,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppScreen.ALERTS) }
            )
            StatBadgeCard(
                title = "Récentes",
                value = recentCount.toString(),
                accent = PeachGlow,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppScreen.SEARCH) }
            )
        }
    }
}

@Composable
private fun ForecastModeHeader(
    showDaily: Boolean,
    onSelectHourly: () -> Unit,
    onSelectDaily: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onSelectHourly)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Prévisions horaires",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (!showDaily) FontWeight.Bold else FontWeight.Medium,
                color = if (!showDaily) SkyDeep else InkSecondary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (!showDaily) SkyPrimary else Color.Transparent)
            )
        }

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onSelectDaily)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "7 Jours",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (showDaily) FontWeight.Bold else FontWeight.Medium,
                color = if (showDaily) SkyDeep else InkSecondary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (showDaily) SkyPrimary else Color.Transparent)
            )
        }
    }
}
