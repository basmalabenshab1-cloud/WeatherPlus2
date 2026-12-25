package com.example.weatherplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.local.room.FavoriteCityEntity
import com.example.weatherplus.ui.components.CityBannerCard
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.theme.CoralDeep
import com.example.weatherplus.ui.theme.CoralSurface
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.WeatherGradients

@Composable
fun FavoritesSection(
    favorites: List<FavoriteCityEntity>,
    onSelectFavorite: (FavoriteCityEntity) -> Unit,
    onDeleteFavorite: (FavoriteCityEntity) -> Unit,
    onMoveFavorite: (Int, Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Villes favorites (${favorites.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        if (favorites.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Text(
                    text = "Aucune ville favorite enregistrée.",
                    modifier = Modifier.padding(18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        } else {
            favorites.forEachIndexed { index, city ->
                val tempLabel = city.lastTemperature?.let { "${it.toInt()}°C" } ?: "--°C"
                val subtitle = listOfNotNull(
                    city.lastDescription,
                    city.country
                ).joinToString(" • ")
                val bannerBrush = if (index % 2 == 0) {
                    WeatherGradients.CityBanner
                } else {
                    WeatherGradients.CityBannerWarm
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CityBannerCard(
                        cityName = city.name,
                        temperatureText = tempLabel,
                        subtitle = subtitle,
                        weatherCode = city.lastWeatherCode ?: 1,
                        brush = bannerBrush,
                        onClick = { onSelectFavorite(city) }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.78f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onMoveFavorite(index, -1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowUpward,
                                        contentDescription = "Monter",
                                        tint = if (index > 0) InkPrimary else InkSecondary.copy(alpha = 0.35f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveFavorite(index, 1) },
                                    enabled = index < favorites.lastIndex,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowDownward,
                                        contentDescription = "Descendre",
                                        tint = if (index < favorites.lastIndex) InkPrimary else InkSecondary.copy(alpha = 0.35f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { onDeleteFavorite(city) },
                            shape = RoundedCornerShape(14.dp),
                            color = CoralSurface,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Supprimer",
                                    tint = CoralDeep,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Suppr.",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralDeep
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
