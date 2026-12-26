package com.example.weatherplus.ui

import android.content.Context
import com.example.weatherplus.data.local.room.WeatherAlertEntity
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.util.sendWeatherAlertNotification

fun evaluateTriggeredAlerts(
    context: Context,
    bundle: CityWeatherBundle,
    alerts: List<WeatherAlertEntity>
): String? {
    val current = bundle.forecast.current ?: return null
    val maxPrecip = bundle.forecast.daily?.maxPrecipitationProbabilities?.firstOrNull()
        ?: bundle.forecast.hourly?.precipitationProbabilities?.maxOrNull()
        ?: 0

    val cityMatch = bundle.city.name.trim()
    val matchedMessages = mutableListOf<String>()

    alerts.filter { it.isEnabled }.forEach { alert ->
        val sameCity = alert.cityName.isBlank() ||
            alert.cityName.equals(cityMatch, ignoreCase = true) ||
            cityMatch.contains(alert.cityName.trim(), ignoreCase = true)

        if (sameCity) {
            val reasons = mutableListOf<String>()
            alert.maxTemperatureThreshold?.let { maxT ->
                if (current.temperature >= maxT) {
                    reasons.add("Temperature ${current.temperature} C >= ${maxT} C")
                }
            }
            alert.minTemperatureThreshold?.let { minT ->
                if (current.temperature <= minT) {
                    reasons.add("Temperature ${current.temperature} C <= ${minT} C")
                }
            }
            alert.maxPrecipitationProbabilityThreshold?.let { precipT ->
                if (maxPrecip >= precipT) {
                    reasons.add("Precipitations ${maxPrecip}% >= ${precipT}%")
                }
            }

            if (reasons.isNotEmpty()) {
                val text = "${bundle.city.name} : ${reasons.joinToString(" • ")}"
                matchedMessages.add(text)
                sendWeatherAlertNotification(
                    context = context,
                    notificationId = 2000 + alert.id,
                    title = "Alerte meteo — ${bundle.city.name}",
                    message = reasons.joinToString(" | ")
                )
            }
        }
    }

    return if (matchedMessages.isNotEmpty()) {
        matchedMessages.joinToString("\n")
    } else {
        null
    }
}
