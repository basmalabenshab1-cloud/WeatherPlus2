package com.example.weatherplus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.ui.components.CityBannerCard
import com.example.weatherplus.ui.components.ComparisonTemperatureChart
import com.example.weatherplus.ui.components.ErrorStatusBanner
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyIce
import com.example.weatherplus.ui.theme.SkyMist
import com.example.weatherplus.ui.theme.SkyPrimary
import com.example.weatherplus.ui.theme.SunCream
import com.example.weatherplus.viewmodel.ComparisonUiState

@Composable
fun ComparisonSection(
    comparisonState: ComparisonUiState,
    availableCityNames: List<String>,
    onCompare: (List<String>) -> Unit,
    onClear: () -> Unit
) {
    var cityA by remember { mutableStateOf("El Jadida") }
    var cityB by remember { mutableStateOf("Casablanca") }
    var extraCity by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Comparaison météorologique",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (comparisonState.bundles.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text(
                        text = "Réinitialiser",
                        color = SunCream,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = cityA,
                        onValueChange = { cityA = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Ville 1") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SkyPrimary,
                            unfocusedBorderColor = SkyMist,
                            focusedLabelColor = SkyDeep,
                            unfocusedLabelColor = InkSecondary,
                            focusedContainerColor = SkyIce,
                            unfocusedContainerColor = SkyIce
                        )
                    )
                    OutlinedTextField(
                        value = cityB,
                        onValueChange = { cityB = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Ville 2") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SkyPrimary,
                            unfocusedBorderColor = SkyMist,
                            focusedLabelColor = SkyDeep,
                            unfocusedLabelColor = InkSecondary,
                            focusedContainerColor = SkyIce,
                            unfocusedContainerColor = SkyIce
                        )
                    )
                }

                OutlinedTextField(
                    value = extraCity,
                    onValueChange = { extraCity = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ville 3 (optionnel)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyPrimary,
                        unfocusedBorderColor = SkyMist,
                        focusedLabelColor = SkyDeep,
                        unfocusedLabelColor = InkSecondary,
                        focusedContainerColor = SkyIce,
                        unfocusedContainerColor = SkyIce
                    )
                )

                if (availableCityNames.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableCityNames.take(6).forEach { suggestion ->
                            Surface(
                                onClick = {
                                    when {
                                        cityA.isBlank() || cityA.equals(suggestion, ignoreCase = true) -> cityA = suggestion
                                        cityB.isBlank() || cityB.equals(suggestion, ignoreCase = true) -> cityB = suggestion
                                        else -> extraCity = suggestion
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SunCream,
                                border = BorderStroke(1.dp, SkyMist)
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val selected = listOf(cityA, cityB, extraCity).filter { it.isNotBlank() }
                        onCompare(selected)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !comparisonState.isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyDeep,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (comparisonState.isLoading) "Comparaison en cours..." else "Comparer les villes",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        comparisonState.errorMessage?.let { err ->
            ErrorStatusBanner(message = err)
        }

        if (comparisonState.bundles.isNotEmpty()) {
            ComparisonTemperatureChart(bundles = comparisonState.bundles)

            comparisonState.bundles.forEach { bundle ->
                val current = bundle.forecast.current
                val desc = current?.weatherCode?.let { mapWeatherCodeToDescription(it) } ?: "Indisponible"
                val precip = bundle.forecast.daily?.maxPrecipitationProbabilities?.firstOrNull() ?: 0

                CityBannerCard(
                    cityName = bundle.city.name,
                    temperatureText = current?.let { "${it.temperature}°C" } ?: "--°C",
                    subtitle = "$desc • Hum. ${current?.humidity ?: 0}% • Pluie $precip%",
                    weatherCode = current?.weatherCode ?: 0,
                    onClick = {}
                )
            }
        }
    }
}
