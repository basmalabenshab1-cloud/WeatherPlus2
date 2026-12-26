package com.example.weatherplus.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.weatherplus.viewmodel.WeatherViewModel
import com.google.android.gms.location.LocationAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

private const val LOCATION_TIMEOUT_MS = 12_000L

private fun isLocationEnabled(context: Context): Boolean {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ?: return false
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        manager.isLocationEnabled
    } else {
        @Suppress("DEPRECATION")
        manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
}

@SuppressLint("MissingPermission")
private fun getLastKnownSystemLocation(context: Context): Location? {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ?: return null
    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
    )
    var bestLocation: Location? = null
    for (provider in providers) {
        try {
            val candidate = manager.getLastKnownLocation(provider) ?: continue
            if (bestLocation == null || candidate.time > bestLocation.time) {
                bestLocation = candidate
            }
        } catch (_: SecurityException) {
            // Ignorer si la permission pour ce fournisseur n'est pas accordee
        } catch (_: IllegalArgumentException) {
            // Ignorer si le fournisseur n'existe pas sur cet appareil
        }
    }
    return bestLocation
}

@SuppressLint("MissingPermission")
fun requestCurrentLocationWeather(
    context: Context,
    weatherViewModel: WeatherViewModel,
    onStatusMessage: (String?) -> Unit,
    onLocationLoaded: (() -> Unit)? = null
) {
    val appContext = context.applicationContext
    val fineGranted = ContextCompat.checkSelfPermission(
        appContext,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        appContext,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (!fineGranted && !coarseGranted) {
        onStatusMessage("Permission GPS refusee : vous pouvez toujours rechercher une ville manuellement.")
        return
    }

    if (!isLocationEnabled(appContext)) {
        onStatusMessage("La localisation (GPS) est desactivee : activez-la dans les parametres de l'appareil.")
        return
    }

    onStatusMessage("Recherche de la position actuelle...")

    val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    val mainHandler = Handler(Looper.getMainLooper())
    val cancellationTokenSource = CancellationTokenSource()
    var activeCallback: LocationCallback? = null
    var resolved = false

    fun cleanup() {
        mainHandler.removeCallbacksAndMessages(null)
        cancellationTokenSource.cancel()
        activeCallback?.let { cb ->
            runCatching { fusedClient.removeLocationUpdates(cb) }
            activeCallback = null
        }
    }

    fun triggerLocationFetch(location: Location) {
        if (resolved) return
        resolved = true
        cleanup()
        onStatusMessage(null)
        weatherViewModel.searchWeatherByLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            labelName = "Position actuelle"
        )
        onLocationLoaded?.invoke()
    }

    fun failWithMessage(message: String) {
        if (resolved) return
        resolved = true
        cleanup()
        onStatusMessage(message)
    }

    val timeoutRunnable = Runnable {
        if (resolved) return@Runnable
        val lastSystem = getLastKnownSystemLocation(appContext)
        if (lastSystem != null) {
            triggerLocationFetch(lastSystem)
        } else {
            failWithMessage(
                "Position GPS indisponible : verifiez le signal GPS (ou reglez une position dans l'emulateur : ... > Location)."
            )
        }
    }
    mainHandler.postDelayed(timeoutRunnable, LOCATION_TIMEOUT_MS)

    fun fallbackToSingleUpdate() {
        if (resolved) return
        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 1_000L)
            .setWaitForAccurateLocation(false)
            .setMaxUpdates(1)
            .setDurationMillis(8_000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val freshLocation = result.lastLocation
                if (freshLocation != null) {
                    triggerLocationFetch(freshLocation)
                } else {
                    val lastSystem = getLastKnownSystemLocation(appContext)
                    if (lastSystem != null) {
                        triggerLocationFetch(lastSystem)
                    } else {
                        failWithMessage(
                            "Position GPS indisponible : reglez une position dans l'emulateur (... > Location) ou saisissez une ville."
                        )
                    }
                }
            }

            override fun onLocationAvailability(availability: LocationAvailability) {
                if (!availability.isLocationAvailable && !resolved) {
                    val lastSystem = getLastKnownSystemLocation(appContext)
                    if (lastSystem != null) {
                        triggerLocationFetch(lastSystem)
                    }
                }
            }
        }
        activeCallback = callback
        try {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
                .addOnFailureListener {
                    val lastSystem = getLastKnownSystemLocation(appContext)
                    if (lastSystem != null) {
                        triggerLocationFetch(lastSystem)
                    } else {
                        failWithMessage(
                            "Impossible d'obtenir la position GPS : verifiez les services de localisation."
                        )
                    }
                }
        } catch (_: SecurityException) {
            failWithMessage("Permission GPS refusee : activez la localisation dans les parametres.")
        } catch (_: Exception) {
            val lastSystem = getLastKnownSystemLocation(appContext)
            if (lastSystem != null) {
                triggerLocationFetch(lastSystem)
            } else {
                failWithMessage("Erreur lors de l'acces au service de localisation.")
            }
        }
    }

    fun fallbackToLastKnown() {
        if (resolved) return
        try {
            fusedClient.lastLocation
                .addOnSuccessListener { lastLoc ->
                    if (lastLoc != null) {
                        triggerLocationFetch(lastLoc)
                    } else {
                        val sysLoc = getLastKnownSystemLocation(appContext)
                        if (sysLoc != null) {
                            triggerLocationFetch(sysLoc)
                        } else {
                            fallbackToSingleUpdate()
                        }
                    }
                }
                .addOnFailureListener {
                    val sysLoc = getLastKnownSystemLocation(appContext)
                    if (sysLoc != null) {
                        triggerLocationFetch(sysLoc)
                    } else {
                        fallbackToSingleUpdate()
                    }
                }
        } catch (_: Exception) {
            val sysLoc = getLastKnownSystemLocation(appContext)
            if (sysLoc != null) {
                triggerLocationFetch(sysLoc)
            } else {
                fallbackToSingleUpdate()
            }
        }
    }

    fun tryCurrentLocation(priority: Int, allowBalancedRetry: Boolean) {
        if (resolved) return
        try {
            fusedClient.getCurrentLocation(priority, cancellationTokenSource.token)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        triggerLocationFetch(location)
                    } else if (allowBalancedRetry) {
                        tryCurrentLocation(
                            priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                            allowBalancedRetry = false
                        )
                    } else {
                        fallbackToLastKnown()
                    }
                }
                .addOnFailureListener {
                    if (allowBalancedRetry) {
                        tryCurrentLocation(
                            priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                            allowBalancedRetry = false
                        )
                    } else {
                        fallbackToLastKnown()
                    }
                }
        } catch (_: Exception) {
            fallbackToLastKnown()
        }
    }

    if (fineGranted) {
        tryCurrentLocation(
            priority = Priority.PRIORITY_HIGH_ACCURACY,
            allowBalancedRetry = true
        )
    } else {
        tryCurrentLocation(
            priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            allowBalancedRetry = false
        )
    }
}
