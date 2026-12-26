package com.example.weatherplus.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

enum class PrimaryNavTab(
    val label: String,
    val icon: ImageVector,
    val defaultScreen: AppScreen
) {
    HOME("Accueil", Icons.Outlined.Home, AppScreen.DASHBOARD),
    SEARCH("Recherche", Icons.Outlined.Search, AppScreen.SEARCH),
    FORECAST("Prévisions", Icons.Outlined.Schedule, AppScreen.HOURLY),
    FAVORITES("Favoris", Icons.Outlined.FavoriteBorder, AppScreen.FAVORITES);

    fun matches(screen: AppScreen): Boolean = when (this) {
        HOME -> screen == AppScreen.DASHBOARD || screen == AppScreen.DETAILS
        SEARCH -> screen == AppScreen.SEARCH
        FORECAST -> screen == AppScreen.HOURLY || screen == AppScreen.DAILY
        FAVORITES -> screen == AppScreen.FAVORITES
    }
}
