package com.example.weatherplus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import com.example.weatherplus.data.local.room.WeatherAlertEntity
import com.example.weatherplus.ui.components.GlassCard
import com.example.weatherplus.ui.theme.CoralAlert
import com.example.weatherplus.ui.theme.CoralDeep
import com.example.weatherplus.ui.theme.CoralSurface
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.PeachDeep
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyIce
import com.example.weatherplus.ui.theme.SkyMist
import com.example.weatherplus.ui.theme.SkyPrimary

@Composable
fun AlertsSection(
    alerts: List<WeatherAlertEntity>,
    defaultCity: String,
    defaultLat: Double,
    defaultLon: Double,
    onAddAlert: (WeatherAlertEntity) -> Unit,
    onToggleAlert: (WeatherAlertEntity, Boolean) -> Unit,
    onDeleteAlert: (WeatherAlertEntity) -> Unit
) {
    var cityInput by remember(defaultCity) { mutableStateOf(defaultCity) }
    var maxTempInput by remember { mutableStateOf("35.0") }
    var minTempInput by remember { mutableStateOf("") }
    var precipInput by remember { mutableStateOf("70") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SkyPrimary,
        unfocusedBorderColor = SkyMist,
        focusedLabelColor = SkyDeep,
        unfocusedLabelColor = InkSecondary,
        focusedContainerColor = SkyIce,
        unfocusedContainerColor = SkyIce
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Alertes météo (${alerts.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ville cible") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = maxTempInput,
                        onValueChange = { maxTempInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Max °C") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = minTempInput,
                        onValueChange = { minTempInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Min °C") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = precipInput,
                        onValueChange = { precipInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Pluie %") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                }
                Button(
                    onClick = {
                        val maxT = maxTempInput.trim().replace(',', '.').toDoubleOrNull()
                        val minT = minTempInput.trim().replace(',', '.').toDoubleOrNull()
                        val precipT = precipInput.trim().toIntOrNull()
                        if (cityInput.isNotBlank() && (maxT != null || minT != null || precipT != null)) {
                            onAddAlert(
                                WeatherAlertEntity(
                                    cityName = cityInput.trim(),
                                    latitude = defaultLat,
                                    longitude = defaultLon,
                                    maxTemperatureThreshold = maxT,
                                    minTemperatureThreshold = minT,
                                    maxPrecipitationProbabilityThreshold = precipT,
                                    isEnabled = true
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyDeep,
                        contentColor = Color.White
                    )
                ) {
                    Text("Ajouter l'alerte", fontWeight = FontWeight.Bold)
                }
            }
        }

        alerts.forEach { alert ->
            val conditions = listOfNotNull(
                alert.maxTemperatureThreshold?.let { "Max >= ${it}°C" },
                alert.minTemperatureThreshold?.let { "Min <= ${it}°C" },
                alert.maxPrecipitationProbabilityThreshold?.let { "Pluie >= ${it}%" }
            ).joinToString(" • ").ifBlank { "Aucun seuil défini" }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                borderColor = if (alert.isEnabled) CoralAlert else SkyMist
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (alert.isEnabled) PeachGlow else SkyMist.copy(alpha = 0.4f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = if (alert.isEnabled) PeachDeep else InkSecondary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = alert.cityName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = conditions,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Switch(
                            checked = alert.isEnabled,
                            onCheckedChange = { onToggleAlert(alert, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SkyPrimary,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = SkyMist
                            )
                        )
                        Surface(
                            onClick = { onDeleteAlert(alert) },
                            shape = RoundedCornerShape(12.dp),
                            color = CoralSurface,
                            border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Supprimer",
                                tint = CoralDeep,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
