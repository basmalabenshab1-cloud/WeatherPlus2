package com.example.weatherplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.ui.components.CircularGaugeRing
import com.example.weatherplus.ui.components.CurrentWeatherCard
import com.example.weatherplus.ui.components.EmptySelectionCard
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.components.WeatherDetailTile
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyPrimary
import java.util.Locale

@Composable
fun DetailsScreenContent(
    bundle: CityWeatherBundle?,
    onGoToSearch: () -> Unit,
    onSaveFavorite: (CityWeatherBundle) -> Unit
) {
    if (bundle == null) {
        EmptySelectionCard(
            title = "Aucun détail météo disponible",
            message = "Recherchez une ville ou utilisez le GPS pour consulter les détails complets.",
            actionLabel = "Aller à la recherche",
            onAction = onGoToSearch
        )
        return
    }

    val current = bundle.forecast.current
    val maxPrecip = bundle.forecast.daily?.maxPrecipitationProbabilities?.firstOrNull()
        ?: bundle.forecast.hourly?.precipitationProbabilities?.maxOrNull()
        ?: 0

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CurrentWeatherCard(bundle = bundle)

        // Precipitation probability card with circular ring gauge
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Indice de précipitation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Probabilité maximale estimée pour aujourd'hui.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%.3f°, %.3f°",
                            bundle.city.latitude,
                            bundle.city.longitude
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SkyDeep
                    )
                }
                CircularGaugeRing(
                    progress = (maxPrecip / 100f).coerceIn(0f, 1f),
                    centerLabel = "$maxPrecip%",
                    ringColor = SkyPrimary
                )
            }
        }

        // Screenshot-inspired rounded Weather Details grid
        if (current != null) {
            Text(
                text = "Détails météorologiques",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeatherDetailTile(
                    icon = Icons.Outlined.DeviceThermostat,
                    label = "Température",
                    value = "${current.temperature}°C",
                    modifier = Modifier.weight(1f)
                )
                WeatherDetailTile(
                    icon = Icons.Outlined.Air,
                    label = "Vent",
                    value = "${current.windSpeed} km/h",
                    modifier = Modifier.weight(1f)
                )
                WeatherDetailTile(
                    icon = Icons.Outlined.WaterDrop,
                    label = "Humidité",
                    value = "${current.humidity}%",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeatherDetailTile(
                    icon = Icons.Outlined.Speed,
                    label = "Pression",
                    value = "${current.pressure} hPa",
                    modifier = Modifier.weight(1f)
                )
                WeatherDetailTile(
                    icon = Icons.Outlined.WaterDrop,
                    label = "Pluie",
                    value = "$maxPrecip%",
                    modifier = Modifier.weight(1f)
                )
                WeatherDetailTile(
                    icon = Icons.Outlined.LocationOn,
                    label = "Pays",
                    value = bundle.city.country ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = { onSaveFavorite(bundle) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SkyDeep,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ajouter cette ville aux favoris", fontWeight = FontWeight.Bold)
        }
    }
}
