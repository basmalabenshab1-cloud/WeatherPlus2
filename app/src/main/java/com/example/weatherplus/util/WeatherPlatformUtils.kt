package com.example.weatherplus.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.weatherplus.viewmodel.WeatherViewModel
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

private const val ALERT_CHANNEL_ID = "weather_alerts_channel"

fun createAlertNotificationChannel(context: Context) {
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
fun sendWeatherAlertNotification(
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
fun requestCurrentLocationWeather(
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
