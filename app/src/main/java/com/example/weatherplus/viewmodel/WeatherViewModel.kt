package com.example.weatherplus.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherplus.data.local.room.FavoriteCityEntity
import com.example.weatherplus.data.local.room.WeatherAlertEntity
import com.example.weatherplus.data.local.room.WeatherHistoryEntity
import com.example.weatherplus.data.local.sqlite.RecentSearchItem
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.data.repository.WeatherRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = false,
    val weatherBundle: CityWeatherBundle? = null,
    val errorMessage: String? = null
)

data class ComparisonUiState(
    val isLoading: Boolean = false,
    val bundles: List<CityWeatherBundle> = emptyList(),
    val errorMessage: String? = null
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository(application.applicationContext)

    val favorites: StateFlow<List<FavoriteCityEntity>> = repository
        .observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val history: StateFlow<List<WeatherHistoryEntity>> = repository
        .observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val alerts: StateFlow<List<WeatherAlertEntity>> = repository
        .observeAlerts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _recentSearches = MutableStateFlow<List<RecentSearchItem>>(emptyList())
    val recentSearches: StateFlow<List<RecentSearchItem>> = _recentSearches.asStateFlow()

    private val _weatherUiState = MutableStateFlow(WeatherUiState())
    val weatherUiState: StateFlow<WeatherUiState> = _weatherUiState.asStateFlow()

    private val _comparisonState = MutableStateFlow(ComparisonUiState())
    val comparisonState: StateFlow<ComparisonUiState> = _comparisonState.asStateFlow()

    init {
        refreshRecentSearches()
    }

    fun refreshRecentSearches(limit: Int = 10) {
        viewModelScope.launch {
            _recentSearches.value = repository.getRecentSearches(limit)
        }
    }

    fun searchWeather(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) {
            _weatherUiState.update { it.copy(errorMessage = "Veuillez saisir un nom de ville") }
            return
        }

        viewModelScope.launch {
            _weatherUiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.fetchWeatherForCity(cleaned)
            result.fold(
                onSuccess = { bundle ->
                    repository.saveRecentSearch(
                        query = bundle.city.name,
                        latitude = bundle.city.latitude,
                        longitude = bundle.city.longitude
                    )
                    refreshRecentSearches()
                    _weatherUiState.update {
                        it.copy(
                            isLoading = false,
                            weatherBundle = bundle,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    repository.saveRecentSearch(cleaned)
                    refreshRecentSearches()
                    _weatherUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Erreur lors de la récupération météo"
                        )
                    }
                }
            )
        }
    }

    fun searchWeatherByLocation(
        latitude: Double,
        longitude: Double,
        labelName: String = "Position actuelle"
    ) {
        viewModelScope.launch {
            _weatherUiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.fetchWeatherByCoordinates(
                latitude = latitude,
                longitude = longitude,
                labelName = labelName
            )
            result.fold(
                onSuccess = { bundle ->
                    repository.saveRecentSearch(
                        query = labelName,
                        latitude = latitude,
                        longitude = longitude
                    )
                    refreshRecentSearches()
                    _weatherUiState.update {
                        it.copy(
                            isLoading = false,
                            weatherBundle = bundle,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _weatherUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Erreur lors de la récupération météo GPS"
                        )
                    }
                }
            )
        }
    }

    fun compareCities(rawCities: List<String>) {
        val cleanedCities = rawCities
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

        if (cleanedCities.size < 2) {
            _comparisonState.update {
                it.copy(errorMessage = "Sélectionnez ou saisissez au moins 2 villes à comparer")
            }
            return
        }

        viewModelScope.launch {
            _comparisonState.update { it.copy(isLoading = true, errorMessage = null) }

            val deferredResults = cleanedCities.map { cityQuery ->
                async { cityQuery to repository.fetchWeatherForCity(cityQuery) }
            }
            val outcomes = deferredResults.awaitAll()

            val succeeded = outcomes.mapNotNull { (_, res) -> res.getOrNull() }
            val failedNames = outcomes.mapNotNull { (name, res) ->
                if (res.isFailure) name else null
            }

            if (succeeded.size < 2) {
                val detail = if (failedNames.isNotEmpty()) {
                    "Impossible de récupérer assez de villes (échec : ${failedNames.joinToString(", ")})"
                } else {
                    "Impossible de comparer les villes sélectionnées"
                }
                _comparisonState.update {
                    it.copy(
                        isLoading = false,
                        bundles = succeeded,
                        errorMessage = detail
                    )
                }
            } else {
                val partialError = if (failedNames.isNotEmpty()) {
                    "Certaines villes n'ont pas pu être chargées : ${failedNames.joinToString(", ")}"
                } else {
                    null
                }
                _comparisonState.update {
                    it.copy(
                        isLoading = false,
                        bundles = succeeded,
                        errorMessage = partialError
                    )
                }
            }
        }
    }

    fun clearComparison() {
        _comparisonState.value = ComparisonUiState()
    }

    fun onSearchSubmitted(query: String, latitude: Double? = null, longitude: Double? = null) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.saveRecentSearch(cleaned, latitude, longitude)
            refreshRecentSearches()
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            repository.clearRecentSearches()
            _recentSearches.value = emptyList()
        }
    }

    fun addFavorite(city: FavoriteCityEntity) {
        viewModelScope.launch {
            repository.addOrUpdateFavorite(city)
        }
    }

    fun updateFavorite(city: FavoriteCityEntity) {
        viewModelScope.launch {
            repository.updateFavorite(city)
        }
    }

    fun deleteFavorite(city: FavoriteCityEntity) {
        viewModelScope.launch {
            repository.removeFavorite(city)
        }
    }

    fun recordHistory(item: WeatherHistoryEntity) {
        viewModelScope.launch {
            repository.recordWeatherHistory(item)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearWeatherHistory()
        }
    }

    fun addAlert(alert: WeatherAlertEntity) {
        viewModelScope.launch {
            repository.addOrUpdateAlert(alert)
        }
    }

    fun updateAlert(alert: WeatherAlertEntity) {
        viewModelScope.launch {
            repository.updateAlert(alert)
        }
    }

    fun deleteAlert(alert: WeatherAlertEntity) {
        viewModelScope.launch {
            repository.removeAlert(alert)
        }
    }
}