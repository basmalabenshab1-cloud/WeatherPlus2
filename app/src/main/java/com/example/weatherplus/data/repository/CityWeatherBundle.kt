package com.example.weatherplus.data.repository

import com.example.weatherplus.data.remote.GeocodingResult
import com.example.weatherplus.data.remote.WeatherForecastResponse

data class CityWeatherBundle(
    val city: GeocodingResult,
    val forecast: WeatherForecastResponse
)
