package com.example.weatherplus.viewmodel

import com.example.weatherplus.data.repository.CityWeatherBundle

data class ComparisonUiState(
    val isLoading: Boolean = false,
    val bundles: List<CityWeatherBundle> = emptyList(),
    val errorMessage: String? = null
)
