package com.example.weatherplus.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppScreen(val label: String, val icon: ImageVector) {
    DASHBOARD("Accueil", Icons.Outlined.Home),
    SEARCH("Recherche", Icons.Outlined.Search),
    DETAILS("Détails", Icons.Outlined.Info),
    HOURLY("Horaires", Icons.Outlined.Schedule),
    DAILY("7 Jours", Icons.Outlined.CalendarMonth),
    FAVORITES("Favoris", Icons.Outlined.FavoriteBorder),
    HISTORY("Historique", Icons.Outlined.History),
    ALERTS("Alertes", Icons.Outlined.NotificationsActive),
    COMPARISON("Comparaison", Icons.Outlined.CompareArrows)
}

val WeatherPrimaryScreens = listOf(
    AppScreen.DASHBOARD,
    AppScreen.SEARCH,
    AppScreen.DETAILS,
    AppScreen.HOURLY,
    AppScreen.DAILY
)

val WeatherToolScreens = listOf(
    AppScreen.FAVORITES,
    AppScreen.COMPARISON,
    AppScreen.ALERTS,
    AppScreen.HISTORY
)
