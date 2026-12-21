package com.example.weatherplus

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherplus.data.local.room.FavoriteCityEntity
import com.example.weatherplus.data.local.room.WeatherAlertEntity
import com.example.weatherplus.data.local.room.WeatherHistoryEntity
import com.example.weatherplus.data.remote.DailyForecastDto
import com.example.weatherplus.data.remote.HourlyForecastDto
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.viewmodel.ComparisonUiState
import com.example.weatherplus.viewmodel.WeatherViewModel
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val ALERT_CHANNEL_ID = "weather_alerts_channel"

private val WowDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFACC15),
    onPrimary = Color(0xFF111827),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFEFF6FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF172554),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFFF97316),
    onTertiary = Color(0xFF1F1308),
    tertiaryContainer = Color(0xFF431407),
    onTertiaryContainer = Color(0xFFFFEDD5),
    background = Color(0xFF090E1A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF334155),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA)
)

enum class AppScreen(val label: String, val icon: ImageVector) {
    DASHBOARD("Tableau de bord", Icons.Outlined.Dashboard),
    SEARCH("Recherche", Icons.Outlined.Search),
    DETAILS("Détails", Icons.Outlined.Info),
    HOURLY("Horaires", Icons.Outlined.Schedule),
    DAILY("7 Jours", Icons.Outlined.CalendarMonth),
    FAVORITES("Favoris", Icons.Outlined.FavoriteBorder),
    HISTORY("Historique", Icons.Outlined.History),
    ALERTS("Alertes", Icons.Outlined.NotificationsActive),
    COMPARISON("Comparaison", Icons.Outlined.CompareArrows)
}

private enum class PrimaryNavGroup(val label: String, val icon: ImageVector, val defaultScreen: AppScreen) {
    HOME("Accueil", Icons.Outlined.Dashboard, AppScreen.DASHBOARD),
    SEARCH("Recherche", Icons.Outlined.Search, AppScreen.SEARCH),
    FORECAST("Prévisions", Icons.Outlined.Schedule, AppScreen.HOURLY),
    MODULES("9 Écrans", Icons.Outlined.GridView, AppScreen.FAVORITES);

    fun matches(screen: AppScreen): Boolean = when (this) {
        HOME -> screen == AppScreen.DASHBOARD || screen == AppScreen.DETAILS
        SEARCH -> screen == AppScreen.SEARCH
        FORECAST -> screen == AppScreen.HOURLY || screen == AppScreen.DAILY
        MODULES -> screen == AppScreen.FAVORITES ||
                screen == AppScreen.HISTORY ||
                screen == AppScreen.ALERTS ||
                screen == AppScreen.COMPARISON
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createAlertNotificationChannel(this)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = WowDarkColorScheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    WeatherHomeScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

private fun createAlertNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            ALERT_CHANNEL_ID,
            "Alertes meteo",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications de seuils de temperature et precipitations"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}

@SuppressLint("MissingPermission")
private fun sendWeatherAlertNotification(
    context: Context,
    notificationId: Int,
    title: String,
    message: String
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }

    val notification = NotificationCompat.Builder(context, ALERT_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(notificationId, notification)
}

@SuppressLint("MissingPermission")
private fun requestCurrentLocationWeather(
    context: Context,
    weatherViewModel: WeatherViewModel,
    onStatusMessage: (String?) -> Unit
) {
    val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    fun triggerLocationFetch(location: Location) {
        onStatusMessage(null)
        weatherViewModel.searchWeatherByLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            labelName = "Position actuelle"
        )
    }

    fun fallbackToSingleUpdate() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        ).setMaxUpdates(1).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                fusedClient.removeLocationUpdates(this)
                val freshLocation = result.lastLocation
                if (freshLocation != null) {
                    triggerLocationFetch(freshLocation)
                } else {
                    onStatusMessage("Position GPS indisponible : reglez une position dans l'emulateur (... > Location) ou saisissez une ville.")
                }
            }
        }
        fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location ->
            if (location != null) {
                triggerLocationFetch(location)
            } else {
                fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                    if (lastLoc != null) {
                        triggerLocationFetch(lastLoc)
                    } else {
                        fallbackToSingleUpdate()
                    }
                }.addOnFailureListener {
                    fallbackToSingleUpdate()
                }
            }
        }
        .addOnFailureListener {
            fallbackToSingleUpdate()
        }
}

@Composable
fun WeatherHomeScreen(
    modifier: Modifier = Modifier,
    weatherViewModel: WeatherViewModel = viewModel()
) {
    val context = LocalContext.current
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WEATHERPLUS",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Station météo intelligente",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = currentScreen.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = currentScreen.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppScreen.entries.forEachIndexed { index, screen ->
                    val selected = currentScreen == screen
                    FilterChip(
                        selected = selected,
                        onClick = { currentScreen = screen },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        label = {
                            Text(
                                text = "${index + 1}. ${screen.label}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    )
                }
            }

            if (weatherUiState.isLoading) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Synchronisation des données météo...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            weatherUiState.errorMessage?.let { error ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            triggeredAlertBanner?.let { banner ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = "Alerte déclenchée :\n$banner",
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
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
                        onGoToSearch = { currentScreen = AppScreen.SEARCH }
                    )
                }

                AppScreen.DAILY -> {
                    DailyScreenContent(
                        bundle = weatherUiState.weatherBundle,
                        onGoToSearch = { currentScreen = AppScreen.SEARCH }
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
                        availableCityNames = (favorites.map { it.name } + recentSearches.map { it.query } + listOf("El Jadida", "Casablanca", "Rabat")).distinct(),
                        onCompare = { cities -> weatherViewModel.compareCities(cities) },
                        onClear = { weatherViewModel.clearComparison() }
                    )
                }
            }
        }

        CleanBottomNavigationBar(
            currentScreen = currentScreen,
            onSelectGroup = { group ->
                if (!group.matches(currentScreen)) {
                    currentScreen = group.defaultScreen
                }
            }
        )
    }
}

@Composable
private fun CleanBottomNavigationBar(
    currentScreen: AppScreen,
    onSelectGroup: (PrimaryNavGroup) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        PrimaryNavGroup.entries.forEach { group ->
            val isSelected = group.matches(currentScreen)
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectGroup(group) },
                icon = {
                    Icon(
                        imageVector = group.icon,
                        contentDescription = group.label
                    )
                },
                label = {
                    Text(
                        text = group.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun DashboardScreenContent(
    bundle: CityWeatherBundle?,
    favoritesCount: Int,
    historyCount: Int,
    alertsCount: Int,
    recentCount: Int,
    onOpenSearch: () -> Unit,
    onGpsClick: () -> Unit,
    onLoadCity: (String) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenSearch,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rechercher", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = onGpsClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "GPS",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (bundle != null) {
            CurrentWeatherCard(bundle = bundle)

            bundle.forecast.hourly?.let { hourly ->
                if (hourly.time.isNotEmpty() && hourly.temperatures.isNotEmpty()) {
                    HourlyTemperatureChartCard(hourly = hourly)
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Aperçu météo rapide",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Charge une ville ou utilise le GPS pour afficher la météo en direct, les prévisions et les graphiques.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onLoadCity("El Jadida") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("El Jadida", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onLoadCity("Casablanca") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Casablanca", color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBadgeCard(
                title = "Favoris",
                value = favoritesCount.toString(),
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatBadgeCard(
                title = "Historique",
                value = historyCount.toString(),
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            StatBadgeCard(
                title = "Alertes",
                value = alertsCount.toString(),
                accent = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            StatBadgeCard(
                title = "Récentes",
                value = recentCount.toString(),
                accent = Color(0xFFA78BFA),
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Accès direct aux modules",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { onNavigate(AppScreen.DETAILS) }) { Text("Détails") }
                    TextButton(onClick = { onNavigate(AppScreen.HOURLY) }) { Text("Horaires") }
                    TextButton(onClick = { onNavigate(AppScreen.DAILY) }) { Text("7 Jours") }
                    TextButton(onClick = { onNavigate(AppScreen.COMPARISON) }) { Text("Comparaison") }
                    TextButton(onClick = { onNavigate(AppScreen.ALERTS) }) { Text("Alertes") }
                }
            }
        }
    }
}

@Composable
private fun StatBadgeCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SearchScreenContent(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    locationNotice: String?,
    recentSearches: List<com.example.weatherplus.data.local.sqlite.RecentSearchItem>,
    weatherBundle: CityWeatherBundle?,
    favoritesCount: Int,
    onSearchSubmit: (String) -> Unit,
    onGpsClick: () -> Unit,
    onClearRecent: () -> Unit,
    onSelectRecent: (String) -> Unit,
    onAddFavoriteFromRecent: (com.example.weatherplus.data.local.sqlite.RecentSearchItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Rechercher une ville") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                onSearchSubmit(searchQuery)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onGpsClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GPS", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        locationNotice?.let { notice ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = notice,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        weatherBundle?.let { bundle ->
            CurrentWeatherCard(bundle = bundle)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recherches récentes (${recentSearches.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (recentSearches.isNotEmpty()) {
                TextButton(onClick = onClearRecent) {
                    Text("Effacer", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (recentSearches.isEmpty()) {
            Text(
                text = "Aucune recherche récente.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recentSearches.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRecent(item.query) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.query, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { onAddFavoriteFromRecent(item) }) {
                                Text("Favori", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Favoris enregistrés : $favoritesCount",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DetailsScreenContent(
    bundle: CityWeatherBundle?,
    onGoToSearch: () -> Unit,
    onSaveFavorite: (CityWeatherBundle) -> Unit
) {
    if (bundle == null) {
        EmptySelectionCard(
            title = "Aucun détail météo disponible",
            message = "Recherchez une ville ou utilisez le GPS pour consulter les détails complets.",
            actionLabel = "Aller à la recherche",
            onAction = onGoToSearch
        )
        return
    }

    val current = bundle.forecast.current
    val maxPrecip = bundle.forecast.daily?.maxPrecipitationProbabilities?.firstOrNull()
        ?: bundle.forecast.hourly?.precipitationProbabilities?.maxOrNull()
        ?: 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CurrentWeatherCard(bundle = bundle)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Indice de précipitation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Coordonnées : ${bundle.city.latitude}, ${bundle.city.longitude}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (current != null) {
                            Text(
                                text = "Température : ${current.temperature} C • Vent : ${current.windSpeed} km/h",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    CircularGaugeRing(
                        progress = (maxPrecip / 100f).coerceIn(0f, 1f),
                        centerLabel = "$maxPrecip%",
                        ringColor = MaterialTheme.colorScheme.secondary
                    )
                }

                Button(
                    onClick = { onSaveFavorite(bundle) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Ajouter cette ville aux favoris", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CircularGaugeRing(
    progress: Float,
    centerLabel: String,
    ringColor: Color
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = Modifier.size(76.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 8.dp.toPx()
            val inset = strokeW / 2f
            val arcSize = Size(size.width - strokeW, size.height - strokeW)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
        Text(
            text = centerLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = ringColor
        )
    }
}

@Composable
private fun HourlyScreenContent(
    bundle: CityWeatherBundle?,
    onGoToSearch: () -> Unit
) {
    val hourly = bundle?.forecast?.hourly
    if (bundle == null || hourly == null || hourly.time.isEmpty() || hourly.temperatures.isEmpty()) {
        EmptySelectionCard(
            title = "Prévisions horaires indisponibles",
            message = "Sélectionnez ou recherchez d'abord une ville pour afficher le graphique et les prévisions horaires.",
            actionLabel = "Rechercher une ville",
            onAction = onGoToSearch
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Ville : ${bundle.city.name}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        HourlyTemperatureChartCard(hourly = hourly)
        HourlyForecastSection(hourly = hourly)
    }
}

@Composable
private fun DailyScreenContent(
    bundle: CityWeatherBundle?,
    onGoToSearch: () -> Unit
) {
    val daily = bundle?.forecast?.daily
    if (bundle == null || daily == null || daily.time.isEmpty()) {
        EmptySelectionCard(
            title = "Prévisions journalières indisponibles",
            message = "Sélectionnez ou recherchez d'abord une ville pour consulter les prévisions sur 7 jours.",
            actionLabel = "Rechercher une ville",
            onAction = onGoToSearch
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Ville : ${bundle.city.name}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        DailyForecastSection(daily = daily)
    }
}

@Composable
private fun EmptySelectionCard(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ComparisonSection(
    comparisonState: ComparisonUiState,
    availableCityNames: List<String>,
    onCompare: (List<String>) -> Unit,
    onClear: () -> Unit
) {
    var cityA by remember { mutableStateOf("El Jadida") }
    var cityB by remember { mutableStateOf("Casablanca") }
    var extraCity by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Comparaison météorologique",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (comparisonState.bundles.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text("Réinitialiser", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = cityA,
                        onValueChange = { cityA = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Ville 1") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = cityB,
                        onValueChange = { cityB = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Ville 2") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = extraCity,
                    onValueChange = { extraCity = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ville 3 (optionnel)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                if (availableCityNames.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableCityNames.take(6).forEach { suggestion ->
                            TextButton(
                                onClick = {
                                    when {
                                        cityA.isBlank() || cityA.equals(suggestion, ignoreCase = true) -> cityA = suggestion
                                        cityB.isBlank() || cityB.equals(suggestion, ignoreCase = true) -> cityB = suggestion
                                        else -> extraCity = suggestion
                                    }
                                }
                            ) {
                                Text(suggestion, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val selected = listOf(cityA, cityB, extraCity).filter { it.isNotBlank() }
                        onCompare(selected)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !comparisonState.isLoading,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (comparisonState.isLoading) "Comparaison en cours..." else "Comparer les villes",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        comparisonState.errorMessage?.let { err ->
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (comparisonState.bundles.isNotEmpty()) {
            ComparisonTemperatureChart(bundles = comparisonState.bundles)

            comparisonState.bundles.forEach { bundle ->
                val current = bundle.forecast.current
                val desc = current?.weatherCode?.let { mapWeatherCodeToDescription(it) } ?: "Indisponible"
                val precip = bundle.forecast.daily?.maxPrecipitationProbabilities?.firstOrNull() ?: 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.3f)) {
                            Text(
                                text = bundle.city.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1.1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = current?.let { "${it.temperature} C" } ?: "-- C",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Hum. ${current?.humidity ?: 0}% • Pluie ${precip}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonTemperatureChart(bundles: List<CityWeatherBundle>) {
    val items = bundles.mapNotNull { b ->
        b.forecast.current?.let { c -> b.city.name to c.temperature }
    }
    if (items.isEmpty()) return

    val minVal = items.minOf { it.second }.coerceAtMost(0.0)
    val maxVal = items.maxOf { it.second }.coerceAtLeast(minVal + 1.0)
    val span = (maxVal - minVal).takeIf { it > 0.1 } ?: 1.0
    val barColor = MaterialTheme.colorScheme.primary
    val baselineColor = MaterialTheme.colorScheme.outline

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Graphique comparatif des températures (C)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val count = items.size
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.45f).coerceAtMost(64.dp.toPx())
                val padTop = 14.dp.toPx()
                val padBottom = 14.dp.toPx()
                val usableHeight = (size.height - padTop - padBottom).coerceAtLeast(1f)

                drawLine(
                    color = baselineColor,
                    start = Offset(0f, size.height - padBottom),
                    end = Offset(size.width, size.height - padBottom),
                    strokeWidth = 1.5.dp.toPx()
                )

                items.forEachIndexed { idx, (_, temp) ->
                    val ratio = ((temp - minVal) / span).toFloat().coerceIn(0.08f, 1f)
                    val barHeight = usableHeight * ratio
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    val top = (size.height - padBottom) - barHeight

                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { (name, temp) ->
                    Text(
                        text = "$name: ${temp} C",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesSection(
    favorites: List<FavoriteCityEntity>,
    onSelectFavorite: (FavoriteCityEntity) -> Unit,
    onDeleteFavorite: (FavoriteCityEntity) -> Unit,
    onMoveFavorite: (Int, Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Villes favorites (${favorites.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (favorites.isEmpty()) {
            Text(
                text = "Aucune ville favorite enregistrée.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            favorites.forEachIndexed { index, city ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFavorite(city) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val subtitle = listOfNotNull(
                                city.country,
                                city.lastTemperature?.let { "${it} C" },
                                city.lastDescription
                            ).joinToString(" • ")
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { onMoveFavorite(index, -1) },
                                enabled = index > 0
                            ) {
                                Text("↑")
                            }
                            TextButton(
                                onClick = { onMoveFavorite(index, 1) },
                                enabled = index < favorites.lastIndex
                            ) {
                                Text("↓")
                            }
                            TextButton(onClick = { onDeleteFavorite(city) }) {
                                Text("Suppr.", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertsSection(
    alerts: List<WeatherAlertEntity>,
    defaultCity: String,
    defaultLat: Double,
    defaultLon: Double,
    onAddAlert: (WeatherAlertEntity) -> Unit,
    onToggleAlert: (WeatherAlertEntity, Boolean) -> Unit,
    onDeleteAlert: (WeatherAlertEntity) -> Unit
) {
    var cityInput by remember(defaultCity) { mutableStateOf(defaultCity) }
    var maxTempInput by remember { mutableStateOf("35.0") }
    var minTempInput by remember { mutableStateOf("") }
    var precipInput by remember { mutableStateOf("70") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Alertes météo (${alerts.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ville cible") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = maxTempInput,
                        onValueChange = { maxTempInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Max C") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = minTempInput,
                        onValueChange = { minTempInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Min C") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = precipInput,
                        onValueChange = { precipInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Pluie %") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Button(
                    onClick = {
                        val maxT = maxTempInput.trim().replace(',', '.').toDoubleOrNull()
                        val minT = minTempInput.trim().replace(',', '.').toDoubleOrNull()
                        val precipT = precipInput.trim().toIntOrNull()
                        if (cityInput.isNotBlank() && (maxT != null || minT != null || precipT != null)) {
                            onAddAlert(
                                WeatherAlertEntity(
                                    cityName = cityInput.trim(),
                                    latitude = defaultLat,
                                    longitude = defaultLon,
                                    maxTemperatureThreshold = maxT,
                                    minTemperatureThreshold = minT,
                                    maxPrecipitationProbabilityThreshold = precipT,
                                    isEnabled = true
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Ajouter l'alerte", fontWeight = FontWeight.Bold)
                }
            }
        }

        alerts.forEach { alert ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = alert.cityName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        val conditions = listOfNotNull(
                            alert.maxTemperatureThreshold?.let { "Max >= ${it} C" },
                            alert.minTemperatureThreshold?.let { "Min <= ${it} C" },
                            alert.maxPrecipitationProbabilityThreshold?.let { "Pluie >= ${it}%" }
                        ).joinToString(" • ").ifBlank { "Aucun seuil défini" }
                        Text(
                            text = conditions,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = alert.isEnabled,
                            onCheckedChange = { onToggleAlert(alert, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        TextButton(onClick = { onDeleteAlert(alert) }) {
                            Text("Suppr.", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySection(
    history: List<WeatherHistoryEntity>,
    onSelectHistory: (WeatherHistoryEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historique (${history.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (history.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Text("Vider", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (history.isEmpty()) {
            Text(
                text = "Aucune consultation enregistrée.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            history.take(10).forEach { item ->
                val dateLabel = formatter.format(Date(item.consultedAtMillis))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectHistory(item) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.cityName} — ${item.temperature} C",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${item.description} • Hum. ${item.humidity}% • Vent ${item.windSpeed} km/h",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentWeatherCard(bundle: CityWeatherBundle) {
    val current = bundle.forecast.current
    val locationLabel = listOfNotNull(
        bundle.city.name,
        bundle.city.admin1,
        bundle.city.country
    ).distinct().joinToString(", ")

    val heroBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1D4ED8),
            Color(0xFF0F172A)
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroBrush)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locationLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    if (current != null) {
                        Text(
                            text = mapWeatherCodeToDescription(current.weatherCode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFBAE6FD)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            if (current != null) {
                Text(
                    text = "${current.temperature}°C",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniTile(
                        icon = Icons.Outlined.WaterDrop,
                        label = "Humidité",
                        value = "${current.humidity}%",
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        icon = Icons.Outlined.Air,
                        label = "Vent",
                        value = "${current.windSpeed} km/h",
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        icon = Icons.Outlined.Speed,
                        label = "Pression",
                        value = "${current.pressure} hPa",
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    text = "Données météo actuelles indisponibles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun MetricMiniTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF090E1A).copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1)
            )
        }
    }
}

@Composable
private fun HourlyTemperatureChartCard(hourly: HourlyForecastDto) {
    val count = minOf(hourly.time.size, hourly.temperatures.size, 12)
    if (count < 2) return

    val times = hourly.time.take(count).map { it.substringAfter("T", it).take(5) }
    val temps = hourly.temperatures.take(count)
    val minTemp = temps.minOrNull() ?: 0.0
    val maxTemp = temps.maxOrNull() ?: 1.0
    val span = (maxTemp - minTemp).takeIf { it > 0.1 } ?: 1.0

    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Courbe températures (12h)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Min ${minTemp} C • Max ${maxTemp} C",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
            ) {
                val padX = 16.dp.toPx()
                val padY = 16.dp.toPx()
                val chartW = (size.width - 2 * padX).coerceAtLeast(1f)
                val chartH = (size.height - 2 * padY).coerceAtLeast(1f)

                for (i in 0..2) {
                    val y = padY + (chartH * i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val points = temps.mapIndexed { index, temp ->
                    val x = padX + (chartW * index / (count - 1).coerceAtLeast(1))
                    val ratio = ((temp - minTemp) / span).toFloat().coerceIn(0f, 1f)
                    val y = padY + chartH * (1f - ratio)
                    Offset(x, y)
                }

                val path = Path().apply {
                    points.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )

                points.forEach { pt ->
                    drawCircle(
                        color = lineColor,
                        radius = 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = Color(0xFF090E1A),
                        radius = 2.dp.toPx(),
                        center = pt
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                times.forEachIndexed { idx, label ->
                    Text(
                        text = "$label (${temps[idx]} C)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastSection(hourly: HourlyForecastDto) {
    val count = minOf(hourly.time.size, hourly.temperatures.size, 12)
    if (count == 0) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Prévisions horaires",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(count) { idx ->
                val hourLabel = hourly.time[idx].substringAfter("T", hourly.time[idx]).take(5)
                val temp = hourly.temperatures[idx]
                val precip = hourly.precipitationProbabilities.getOrNull(idx) ?: 0
                val code = hourly.weatherCodes.getOrNull(idx) ?: 0

                Card(
                    modifier = Modifier.width(116.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = hourLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "${temp} C",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = mapWeatherCodeToDescription(code),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Text(
                            text = "Pluie : ${precip}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93C5FD)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastSection(daily: DailyForecastDto) {
    val count = minOf(
        daily.time.size,
        daily.maxTemperatures.size,
        daily.minTemperatures.size,
        7
    )
    if (count == 0) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Prévisions sur ${count} jours",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (idx in 0 until count) {
                val dayLabel = daily.time[idx]
                val minT = daily.minTemperatures[idx]
                val maxT = daily.maxTemperatures[idx]
                val precipMax = daily.maxPrecipitationProbabilities.getOrNull(idx) ?: 0
                val code = daily.weatherCodes.getOrNull(idx) ?: 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.3f)) {
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mapWeatherCodeToDescription(code),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Pluie : ${precipMax}%",
                            modifier = Modifier.weight(0.9f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "${minT}° / ${maxT}°",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}