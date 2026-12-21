package com.example.weatherplus.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_cities")
data class FavoriteCityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val country: String? = null,
    val latitude: Double,
    val longitude: Double,
    val sortOrder: Int = 0,
    val lastTemperature: Double? = null,
    val lastWeatherCode: Int? = null,
    val lastDescription: String? = null
)

@Entity(tableName = "weather_history")
data class WeatherHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val weatherCode: Int,
    val description: String,
    val consultedAtMillis: Long
)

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