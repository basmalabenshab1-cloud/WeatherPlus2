package com.example.weatherplus.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_alerts")
data class WeatherAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val maxTemperatureThreshold: Double? = null,
    val minTemperatureThreshold: Double? = null,
    val maxPrecipitationProbabilityThreshold: Int? = null,
    val isEnabled: Boolean = true
)
