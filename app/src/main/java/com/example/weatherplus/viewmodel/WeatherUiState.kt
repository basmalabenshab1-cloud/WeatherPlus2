package com.example.weatherplus.viewmodel

import com.example.weatherplus.data.repository.CityWeatherBundle

data class WeatherUiState(
    val isLoading: Boolean = false,
    val weatherBundle: CityWeatherBundle? = null,
    val errorMessage: String? = null
)
