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
import com.example.weatherplus.model.AppScreen
import com.example.weatherplus.ui.components.AlertTriggeredBanner
import com.example.weatherplus.ui.components.ErrorStatusBanner
import com.example.weatherplus.ui.components.LoadingStatusBanner
import com.example.weatherplus.ui.components.LocationNoticeBanner
import com.example.weatherplus.ui.components.SkyBackground
import com.example.weatherplus.ui.components.WeatherBottomBar
import com.example.weatherplus.ui.components.WeatherSidebarDrawer
import com.example.weatherplus.ui.components.WeatherTopBar
import com.example.weatherplus.util.requestCurrentLocationWeather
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

    fun navigateToWeatherOnLocationLoaded() {
        if (currentScreen !in setOf(
                AppScreen.DASHBOARD,
                AppScreen.SEARCH,
                AppScreen.DETAILS,
                AppScreen.HOURLY,
                AppScreen.DAILY
            )
        ) {
            currentScreen = AppScreen.DASHBOARD
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            locationNotice = null
            requestCurrentLocationWeather(
                context = context,
                weatherViewModel = weatherViewModel,
                onStatusMessage = { msg -> locationNotice = msg },
                onLocationLoaded = { navigateToWeatherOnLocationLoaded() }
            )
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
            locationNotice = null
            requestCurrentLocationWeather(
                context = context,
                weatherViewModel = weatherViewModel,
                onStatusMessage = { msg -> locationNotice = msg },
                onLocationLoaded = { navigateToWeatherOnLocationLoaded() }
            )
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
        triggeredAlertBanner = evaluateTriggeredAlerts(
            context = context,
            bundle = bundle,
            alerts = alerts
        )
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

                        if (currentScreen != AppScreen.SEARCH) {
                            locationNotice?.let { notice ->
                                LocationNoticeBanner(message = notice)
                            }
                        }

                        triggeredAlertBanner?.let { banner ->
                            AlertTriggeredBanner(bannerText = banner)
                        }

                        WeatherAppContent(
                            currentScreen = currentScreen,
                            searchQuery = searchQuery,
                            locationNotice = locationNotice,
                            recentSearches = recentSearches,
                            favorites = favorites,
                            history = history,
                            alerts = alerts,
                            weatherUiState = weatherUiState,
                            comparisonState = comparisonState,
                            weatherViewModel = weatherViewModel,
                            onScreenChange = { currentScreen = it },
                            onSearchQueryChange = { searchQuery = it },
                            onClearLocationNotice = { locationNotice = null },
                            onGpsClick = { triggerGpsFetch() }
                        )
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
