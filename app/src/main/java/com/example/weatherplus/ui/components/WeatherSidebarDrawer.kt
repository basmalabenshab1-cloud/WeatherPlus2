package com.example.weatherplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import com.example.weatherplus.data.repository.CityWeatherBundle
import com.example.weatherplus.model.AppScreen
import com.example.weatherplus.model.WeatherPrimaryScreens
import com.example.weatherplus.model.WeatherToolScreens
import com.example.weatherplus.ui.theme.GlassBorderSubtle
import com.example.weatherplus.ui.theme.GlassWhiteOverlay
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.InkSecondary
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.SkyDeep
import com.example.weatherplus.ui.theme.SkyDivider
import com.example.weatherplus.ui.theme.SkyIce
import com.example.weatherplus.ui.theme.SkyMist
import com.example.weatherplus.ui.theme.SkyPrimary
import com.example.weatherplus.ui.theme.SunCream
import com.example.weatherplus.ui.theme.WeatherGradients

@Composable
fun WeatherSidebarDrawer(
    currentScreen: AppScreen,
    weatherBundle: CityWeatherBundle?,
    favoritesCount: Int,
    alertsCount: Int,
    historyCount: Int,
    onSelectScreen: (AppScreen) -> Unit,
    onHideDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(304.dp),
        drawerContainerColor = SkyIce,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            // Gradient sidebar header with explicit Hide button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WeatherGradients.DrawerHeader)
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "WeatherPlus",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Navigation rapide",
                                style = MaterialTheme.typography.bodySmall,
                                color = SunCream.copy(alpha = 0.92f)
                            )
                        }

                        // Explicit Hide button as requested
                        Surface(
                            onClick = onHideDrawer,
                            shape = RoundedCornerShape(14.dp),
                            color = GlassWhiteOverlay,
                            border = BorderStroke(1.dp, GlassBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Masquer le menu",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Masquer",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Active city snapshot card inside sidebar header
                    weatherBundle?.let { bundle ->
                        val current = bundle.forecast.current
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, GlassBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bundle.city.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = current?.weatherCode?.let {
                                            mapWeatherCodeToDescription(it)
                                        } ?: "En attente",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SkyMist
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    WeatherIllustration(
                                        weatherCode = current?.weatherCode ?: 0,
                                        modifier = Modifier.size(38.dp),
                                        showRays = false
                                    )
                                    Text(
                                        text = current?.let { "${it.temperature.toInt()}°" } ?: "--°",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SidebarSectionHeader(text = "Météo")
            WeatherPrimaryScreens.forEach { screen ->
                SidebarNavRow(
                    screen = screen,
                    selected = currentScreen == screen,
                    badgeText = null,
                    onClick = { onSelectScreen(screen) }
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                color = SkyDivider
            )

            SidebarSectionHeader(text = "Outils & Suivi")
            WeatherToolScreens.forEach { screen ->
                val badge = when (screen) {
                    AppScreen.FAVORITES -> favoritesCount.takeIf { it > 0 }?.toString()
                    AppScreen.ALERTS -> alertsCount.takeIf { it > 0 }?.toString()
                    AppScreen.HISTORY -> historyCount.takeIf { it > 0 }?.toString()
                    else -> null
                }
                SidebarNavRow(
                    screen = screen,
                    selected = currentScreen == screen,
                    badgeText = badge,
                    onClick = { onSelectScreen(screen) }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SidebarSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = InkSecondary,
        modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp)
    )
}

@Composable
private fun SidebarNavRow(
    screen: AppScreen,
    selected: Boolean,
    badgeText: String?,
    onClick: () -> Unit
) {
    val bgColor = if (selected) SkyPrimary.copy(alpha = 0.16f) else Color.Transparent
    val iconTint = if (selected) SkyDeep else InkSecondary
    val textColor = if (selected) SkyDeep else InkPrimary

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = if (selected) BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.35f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = screen.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = screen.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            if (badgeText != null) {
                Surface(
                    shape = CircleShape,
                    color = if (selected) SkyDeep else PeachGlow
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else InkPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
