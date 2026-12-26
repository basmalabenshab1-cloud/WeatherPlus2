package com.example.weatherplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.components.EmptySelectionCard
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.theme.GlassBorder
import com.example.weatherplus.ui.theme.GlassWhiteSoft
import com.example.weatherplus.ui.theme.InkPrimary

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
