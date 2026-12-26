package com.example.weatherplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherplus.ui.theme.CoralAlert
import com.example.weatherplus.ui.theme.CoralInk
import com.example.weatherplus.ui.theme.CoralSurface
import com.example.weatherplus.ui.theme.InkPrimary
import com.example.weatherplus.ui.theme.PeachDeep
import com.example.weatherplus.ui.theme.PeachGlow
import com.example.weatherplus.ui.theme.PeachSurface
import com.example.weatherplus.ui.theme.SkyPrimary

@Composable
fun LoadingStatusBanner(modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.5.dp,
                color = SkyPrimary
            )
            Text(
                text = "Synchronisation des données météo...",
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary
            )
        }
    }
}

@Composable
fun ErrorStatusBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CoralAlert),
        colors = CardDefaults.cardColors(containerColor = CoralSurface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = CoralInk,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                color = CoralInk,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun LocationNoticeBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        containerColor = PeachSurface,
        borderColor = PeachGlow
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            color = PeachDeep,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun AlertTriggeredBanner(
    bannerText: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CoralAlert),
        colors = CardDefaults.cardColors(containerColor = PeachSurface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(PeachGlow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = PeachDeep,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "Alerte déclenchée :\n$bannerText",
                color = PeachDeep,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
