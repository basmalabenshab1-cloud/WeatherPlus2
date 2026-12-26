package com.example.weatherplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.theme.GlassBorderSubtle
import com.example.weatherplus.ui.theme.SunCream
import com.example.weatherplus.ui.theme.WeatherGradients

@Composable
fun CurrentWeatherCard(
    bundle: CityWeatherBundle,
    modifier: Modifier = Modifier
) {
    val current = bundle.forecast.current
    val locationLabel = listOfNotNull(
        bundle.city.name,
        bundle.city.admin1,
        bundle.city.country
    ).distinct().joinToString(", ")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, GlassBorderSubtle),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WeatherGradients.HeroCard)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = locationLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (current != null) {
                        Text(
                            text = mapWeatherCodeToDescription(current.weatherCode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SunCream
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${current.temperature}°C",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                WeatherIllustration(
                    weatherCode = current?.weatherCode ?: 0,
                    modifier = Modifier.size(92.dp)
                )
            }

            if (current != null) {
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
                Text(
                    text = "Données météo actuelles indisponibles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }
}
