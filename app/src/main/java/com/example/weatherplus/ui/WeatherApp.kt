package com.example.weatherplus.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherplus.data.local.room.FavoriteCityEntity
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.model.AppScreen
import com.example.weatherplus.ui.components.AlertTriggeredBanner
import com.example.weatherplus.ui.components.ErrorStatusBanner
import com.example.weatherplus.ui.components.LoadingStatusBanner
import com.example.weatherplus.ui.components.SkyBackground
import com.example.weatherplus.ui.components.WeatherBottomBar
import com.example.weatherplus.ui.components.WeatherSidebarDrawer
import com.example.weatherplus.ui.components.WeatherTopBar
import com.example.weatherplus.ui.screens.AlertsSection
import com.example.weatherplus.ui.screens.ComparisonSection
import com.example.weatherplus.ui.screens.DailyScreenContent
import com.example.weatherplus.ui.screens.DashboardScreenContent
import com.example.weatherplus.ui.screens.DetailsScreenContent
import com.example.weatherplus.ui.screens.FavoritesSection
import com.example.weatherplus.ui.screens.HistorySection
import com.example.weatherplus.ui.screens.HourlyScreenContent
import com.example.weatherplus.ui.screens.SearchScreenContent
import com.example.weatherplus.util.requestCurrentLocationWeather
import com.example.weatherplus.util.sendWeatherAlertNotification
import com.example.weatherplus.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch

@Composable
fun WeatherApp(
    weatherViewModel: WeatherViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val recentSearches by weatherViewModel.recentSearches.collectAsState()
    val favorites by weatherViewModel.favorites.collectAsState()
    val history by weatherViewModel.history.collectAsState()
    val alerts by weatherViewModel.alerts.collectAsState()
    val weatherUiState by weatherViewModel.weatherUiState.collectAsState()
    val comparisonState by weatherViewModel.comparisonState.collectAsState()

    var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }
    var searchQuery by remember { mutableStateOf("") }
    var locationNotice by remember { mutableStateOf<String?>(null) }
    var triggeredAlertBanner by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            locationNotice = null
            requestCurrentLocationWeather(context, weatherViewModel) { msg ->
                locationNotice = msg
            }
        } else {
            locationNotice = "Permission GPS refusee : vous pouvez toujours rechercher une ville manuellement."
        }
    }

    fun triggerGpsFetch() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            requestCurrentLocationWeather(context, weatherViewModel) { msg ->
                locationNotice = msg
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(weatherUiState.weatherBundle, alerts) {
        val bundle = weatherUiState.weatherBundle ?: return@LaunchedEffect
        val current = bundle.forecast.current ?: return@LaunchedEffect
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

        triggeredAlertBanner = if (matchedMessages.isNotEmpty()) {
            matchedMessages.joinToString("\n")
        } else {
            null
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            WeatherSidebarDrawer(
                currentScreen = currentScreen,
                weatherBundle = weatherUiState.weatherBundle,
                favoritesCount = favorites.size,
                alertsCount = alerts.size,
                historyCount = history.size,
                onSelectScreen = { target ->
                    currentScreen = target
                    scope.launch { drawerState.close() }
                },
                onHideDrawer = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        SkyBackground {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    WeatherTopBar(
                        currentScreen = currentScreen,
                        onOpenSidebar = {
                            scope.launch { drawerState.open() }
                        },
                        onGpsClick = { triggerGpsFetch() }
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (weatherUiState.isLoading) {
                            LoadingStatusBanner()
                        }

                        weatherUiState.errorMessage?.let { error ->
                            ErrorStatusBanner(message = error)
                        }

                        triggeredAlertBanner?.let { banner ->
                            AlertTriggeredBanner(bannerText = banner)
                        }

                        when (currentScreen) {
                            AppScreen.DASHBOARD -> {
                                DashboardScreenContent(
                                    bundle = weatherUiState.weatherBundle,
                                    favoritesCount = favorites.size,
                                    historyCount = history.size,
                                    alertsCount = alerts.size,
                                    recentCount = recentSearches.size,
                                    onOpenSearch = { currentScreen = AppScreen.SEARCH },
                                    onGpsClick = { triggerGpsFetch() },
                                    onLoadCity = { city ->
                                        locationNotice = null
                                        weatherViewModel.searchWeather(city)
                                    },
                                    onNavigate = { target -> currentScreen = target }
                                )
                            }

                            AppScreen.SEARCH -> {
                                SearchScreenContent(
                                    searchQuery = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    locationNotice = locationNotice,
                                    recentSearches = recentSearches,
                                    weatherBundle = weatherUiState.weatherBundle,
                                    favoritesCount = favorites.size,
                                    onSearchSubmit = { query ->
                                        locationNotice = null
                                        weatherViewModel.searchWeather(query)
                                        searchQuery = ""
                                    },
                                    onGpsClick = { triggerGpsFetch() },
                                    onClearRecent = { weatherViewModel.clearRecentSearches() },
                                    onSelectRecent = { query ->
                                        searchQuery = query
                                        locationNotice = null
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
                                    onGoToSearch = { currentScreen = AppScreen.SEARCH },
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
                                    onGoToSearch = { currentScreen = AppScreen.SEARCH },
                                    onSwitchToDaily = { currentScreen = AppScreen.DAILY }
                                )
                            }

                            AppScreen.DAILY -> {
                                DailyScreenContent(
                                    bundle = weatherUiState.weatherBundle,
                                    onGoToSearch = { currentScreen = AppScreen.SEARCH },
                                    onSwitchToHourly = { currentScreen = AppScreen.HOURLY }
                                )
                            }

                            AppScreen.FAVORITES -> {
                                FavoritesSection(
                                    favorites = favorites,
                                    onSelectFavorite = { city ->
                                        weatherViewModel.searchWeather(city.name)
                                        currentScreen = AppScreen.DETAILS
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
                                        currentScreen = AppScreen.DETAILS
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

                    WeatherBottomBar(
                        currentScreen = currentScreen,
                        onSelectTab = { tab ->
                            if (!tab.matches(currentScreen)) {
                                currentScreen = tab.defaultScreen
                            }
                        }
                    )
                }
            }
        }
    }
}
