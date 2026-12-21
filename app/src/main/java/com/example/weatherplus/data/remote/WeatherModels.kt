package com.example.weatherplus.data.remote

import com.google.gson.annotations.SerializedName

data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

data class GeocodingResult(
    val id: Int = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null
)

data class WeatherForecastResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val current: CurrentWeatherDto? = null,
    val hourly: HourlyForecastDto? = null,
    val daily: DailyForecastDto? = null
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double = 0.0,
    @SerializedName("relative_humidity_2m") val humidity: Int = 0,
    @SerializedName("wind_speed_10m") val windSpeed: Double = 0.0,
    @SerializedName("surface_pressure") val pressure: Double = 0.0,
    @SerializedName("weather_code") val weatherCode: Int = 0
)

data class HourlyForecastDto(
    val time: List<String> = emptyList(),
    @SerializedName("temperature_2m") val temperatures: List<Double> = emptyList(),
    @SerializedName("precipitation_probability") val precipitationProbabilities: List<Int> = emptyList(),
    @SerializedName("weather_code") val weatherCodes: List<Int> = emptyList()
)

data class DailyForecastDto(
    val time: List<String> = emptyList(),
    @SerializedName("weather_code") val weatherCodes: List<Int> = emptyList(),
    @SerializedName("temperature_2m_max") val maxTemperatures: List<Double> = emptyList(),
    @SerializedName("temperature_2m_min") val minTemperatures: List<Double> = emptyList(),
    @SerializedName("precipitation_probability_max") val maxPrecipitationProbabilities: List<Int> = emptyList()
)

fun mapWeatherCodeToDescription(code: Int): String = when (code) {
    0 -> "Ciel dégagé"
    1, 2 -> "Partiellement nuageux"
    3 -> "Couvert"
    45, 48 -> "Brouillard"
    51, 53, 55 -> "Bruine"
    56, 57 -> "Bruine verglaçante"
    61, 63, 65 -> "Pluie"
    66, 67 -> "Pluie verglaçante"
    71, 73, 75, 77 -> "Neige"
    80, 81, 82 -> "Averses de pluie"
    85, 86 -> "Averses de neige"
    95 -> "Orage"
    96, 99 -> "Orage avec grêle"
    else -> "Conditions variables"
}