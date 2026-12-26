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
import com.example.weatherplus.ui.components.HourlyTemperatureChartCard
import com.example.weatherplus.ui.theme.GlassBorder
import com.example.weatherplus.ui.theme.GlassWhiteSoft
import com.example.weatherplus.ui.theme.InkPrimary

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
