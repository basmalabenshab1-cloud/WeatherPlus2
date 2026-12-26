package com.example.weatherplus.ui

import androidx.compose.runtime.Composable
import com.example.weatherplus.data.local.room.FavoriteCityEntity
import com.example.weatherplus.data.local.room.WeatherAlertEntity
import com.example.weatherplus.data.local.room.WeatherHistoryEntity
import com.example.weatherplus.data.local.sqlite.RecentSearchItem
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.model.AppScreen
import com.example.weatherplus.ui.screens.AlertsSection
import com.example.weatherplus.ui.screens.ComparisonSection
import com.example.weatherplus.ui.screens.DailyScreenContent
import com.example.weatherplus.ui.screens.DashboardScreenContent
import com.example.weatherplus.ui.screens.DetailsScreenContent
import com.example.weatherplus.ui.screens.FavoritesSection
import com.example.weatherplus.ui.screens.HistorySection
import com.example.weatherplus.ui.screens.HourlyScreenContent
import com.example.weatherplus.ui.screens.SearchScreenContent
import com.example.weatherplus.viewmodel.ComparisonUiState
import com.example.weatherplus.viewmodel.WeatherUiState
import com.example.weatherplus.viewmodel.WeatherViewModel

@Composable
internal fun WeatherAppContent(
    currentScreen: AppScreen,
    searchQuery: String,
    locationNotice: String?,
    recentSearches: List<RecentSearchItem>,
    favorites: List<FavoriteCityEntity>,
    history: List<WeatherHistoryEntity>,
    alerts: List<WeatherAlertEntity>,
    weatherUiState: WeatherUiState,
    comparisonState: ComparisonUiState,
    weatherViewModel: WeatherViewModel,
    onScreenChange: (AppScreen) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearLocationNotice: () -> Unit,
    onGpsClick: () -> Unit
) {
    when (currentScreen) {
        AppScreen.DASHBOARD -> {
            DashboardScreenContent(
                bundle = weatherUiState.weatherBundle,
                favoritesCount = favorites.size,
                historyCount = history.size,
                alertsCount = alerts.size,
                recentCount = recentSearches.size,
                onOpenSearch = { onScreenChange(AppScreen.SEARCH) },
                onGpsClick = onGpsClick,
                onLoadCity = { city ->
                    onClearLocationNotice()
                    weatherViewModel.searchWeather(city)
                },
                onNavigate = onScreenChange
            )
        }

        AppScreen.SEARCH -> {
            SearchScreenContent(
                searchQuery = searchQuery,
                onQueryChange = onSearchQueryChange,
                locationNotice = locationNotice,
                recentSearches = recentSearches,
                weatherBundle = weatherUiState.weatherBundle,
                favoritesCount = favorites.size,
                onSearchSubmit = { query ->
                    onClearLocationNotice()
                    weatherViewModel.searchWeather(query)
                    onSearchQueryChange("")
                },
                onGpsClick = onGpsClick,
                onClearRecent = { weatherViewModel.clearRecentSearches() },
                onSelectRecent = { query ->
                    onSearchQueryChange(query)
                    onClearLocationNotice()
                    weatherViewModel.searchWeather(query)
                },
                onAddFavoriteFromRecent = { item ->
                    val matchingBundle = weatherUiState.weatherBundle
                        ?.takeIf { it.city.name.equals(item.query, ignoreCase = true) }
                    val lat = matchingBundle?.city?.latitude ?: item.latitude ?: 0.0
                    val lon = matchingBundle?.city?.longitude ?: item.longitude ?: 0.0
                    weatherViewModel.addFavorite(
                        FavoriteCityEntity(
                            name = item.query,
                            country = matchingBundle?.city?.country,
                            latitude = lat,
                            longitude = lon,
                            sortOrder = favorites.size,
                            lastTemperature = matchingBundle?.forecast?.current?.temperature,
                            lastWeatherCode = matchingBundle?.forecast?.current?.weatherCode,
                            lastDescription = matchingBundle?.forecast?.current?.weatherCode?.let {
                                mapWeatherCodeToDescription(it)
                            }
                        )
                    )
                }
            )
        }

        AppScreen.DETAILS -> {
            DetailsScreenContent(
                bundle = weatherUiState.weatherBundle,
                onGoToSearch = { onScreenChange(AppScreen.SEARCH) },
                onSaveFavorite = { bundle ->
                    weatherViewModel.addFavorite(
                        FavoriteCityEntity(
                            name = bundle.city.name,
                            country = bundle.city.country,
                            latitude = bundle.city.latitude,
                            longitude = bundle.city.longitude,
                            sortOrder = favorites.size,
                            lastTemperature = bundle.forecast.current?.temperature,
                            lastWeatherCode = bundle.forecast.current?.weatherCode,
                            lastDescription = bundle.forecast.current?.weatherCode?.let {
                                mapWeatherCodeToDescription(it)
                            }
                        )
                    )
                }
            )
        }

        AppScreen.HOURLY -> {
            HourlyScreenContent(
                bundle = weatherUiState.weatherBundle,
                onGoToSearch = { onScreenChange(AppScreen.SEARCH) },
                onSwitchToDaily = { onScreenChange(AppScreen.DAILY) }
            )
        }

        AppScreen.DAILY -> {
            DailyScreenContent(
                bundle = weatherUiState.weatherBundle,
                onGoToSearch = { onScreenChange(AppScreen.SEARCH) },
                onSwitchToHourly = { onScreenChange(AppScreen.HOURLY) }
            )
        }

        AppScreen.FAVORITES -> {
            FavoritesSection(
                favorites = favorites,
                onSelectFavorite = { city ->
                    weatherViewModel.searchWeather(city.name)
                    onScreenChange(AppScreen.DETAILS)
                },
                onDeleteFavorite = { city -> weatherViewModel.deleteFavorite(city) },
                onMoveFavorite = { index, delta ->
                    val targetIndex = index + delta
                    if (targetIndex in favorites.indices) {
                        val currentCity = favorites[index]
                        val swapCity = favorites[targetIndex]
                        val currentOrder = currentCity.sortOrder.takeIf { it != index } ?: index
                        val swapOrder = swapCity.sortOrder.takeIf { it != targetIndex } ?: targetIndex
                        val finalCurrentOrder = if (currentOrder == swapOrder) targetIndex else swapOrder
                        val finalSwapOrder = if (currentOrder == swapOrder) index else currentOrder
                        weatherViewModel.updateFavorite(currentCity.copy(sortOrder = finalCurrentOrder))
                        weatherViewModel.updateFavorite(swapCity.copy(sortOrder = finalSwapOrder))
                    }
                }
            )
        }

        AppScreen.HISTORY -> {
            HistorySection(
                history = history,
                onSelectHistory = { item ->
                    weatherViewModel.searchWeather(item.cityName)
                    onScreenChange(AppScreen.DETAILS)
                },
                onClearHistory = { weatherViewModel.clearHistory() }
            )
        }

        AppScreen.ALERTS -> {
            AlertsSection(
                alerts = alerts,
                defaultCity = weatherUiState.weatherBundle?.city?.name ?: "Casablanca",
                defaultLat = weatherUiState.weatherBundle?.city?.latitude ?: 33.5731,
                defaultLon = weatherUiState.weatherBundle?.city?.longitude ?: -7.5898,
                onAddAlert = { alert -> weatherViewModel.addAlert(alert) },
                onToggleAlert = { alert, enabled ->
                    weatherViewModel.updateAlert(alert.copy(isEnabled = enabled))
                },
                onDeleteAlert = { alert -> weatherViewModel.deleteAlert(alert) }
            )
        }

        AppScreen.COMPARISON -> {
            ComparisonSection(
                comparisonState = comparisonState,
                availableCityNames = (
                    favorites.map { it.name } +
                        recentSearches.map { it.query } +
                        listOf("El Jadida", "Casablanca", "Rabat")
                    ).distinct(),
                onCompare = { cities -> weatherViewModel.compareCities(cities) },
                onClear = { weatherViewModel.clearComparison() }
            )
        }
    }
}
