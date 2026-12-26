package com.example.weatherplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.weatherplus.model.AppScreen
import com.example.weatherplus.ui.theme.GlassBorderSubtle
import com.example.weatherplus.ui.theme.GlassWhiteOverlay
import com.example.weatherplus.ui.theme.SunCream

@Composable
fun WeatherTopBar(
    currentScreen: AppScreen,
    onOpenSidebar: () -> Unit,
    onGpsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sidebar toggle button
        Surface(
            onClick = onOpenSidebar,
            shape = CircleShape,
            color = GlassWhiteOverlay,
            border = BorderStroke(1.dp, GlassBorderSubtle),
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Ouvrir le menu",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = if (currentScreen == AppScreen.DASHBOARD) "WeatherPlus" else currentScreen.label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (currentScreen == AppScreen.DASHBOARD) {
                Text(
                    text = "Station météo",
                    style = MaterialTheme.typography.labelSmall,
                    color = SunCream.copy(alpha = 0.95f),
                    maxLines = 1
                )
            }
        }

        // Quick GPS trigger button
        Surface(
            onClick = onGpsClick,
            shape = CircleShape,
            color = GlassWhiteOverlay,
            border = BorderStroke(1.dp, GlassBorderSubtle),
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Localisation GPS",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
