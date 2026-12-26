package com.example.weatherplus.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.theme.SunCream

@Composable
fun HeroWeatherDisplay(
    bundle: CityWeatherBundle,
    modifier: Modifier = Modifier
) {
    val current = bundle.forecast.current
    val daily = bundle.forecast.daily
    val locationLabel = listOfNotNull(
        bundle.city.name,
        bundle.city.admin1
    ).distinct().joinToString(", ")
    val todayMin = daily?.minTemperatures?.firstOrNull()
    val todayMax = daily?.maxTemperatures?.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = locationLabel,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (current != null) {
            Text(
                text = "${current.temperature}°C",
                fontSize = 54.sp,
                lineHeight = 58.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Text(
                text = mapWeatherCodeToDescription(current.weatherCode),
                style = MaterialTheme.typography.titleMedium,
                color = SunCream,
                fontWeight = FontWeight.Medium
            )

            if (todayMin != null && todayMax != null) {
                Text(
                    text = "Min ${todayMin}° / Max ${todayMax}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }

            WeatherIllustration(
                weatherCode = current.weatherCode,
                modifier = Modifier
                    .size(164.dp)
                    .padding(vertical = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroMetricTile(
                    icon = Icons.Outlined.WaterDrop,
                    label = "Humidité",
                    value = "${current.humidity}%",
                    modifier = Modifier.weight(1f)
                )
                HeroMetricTile(
                    icon = Icons.Outlined.Air,
                    label = "Vent",
                    value = "${current.windSpeed} km/h",
                    modifier = Modifier.weight(1f)
                )
                HeroMetricTile(
                    icon = Icons.Outlined.Speed,
                    label = "Pression",
                    value = "${current.pressure} hPa",
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Données météo actuelles indisponibles",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}
