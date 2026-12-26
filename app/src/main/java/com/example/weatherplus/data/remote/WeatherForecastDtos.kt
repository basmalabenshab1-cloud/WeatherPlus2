package com.example.weatherplus.data.remote

import com.google.gson.annotations.SerializedName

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
