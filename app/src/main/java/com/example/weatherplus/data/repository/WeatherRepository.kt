package com.example.weatherplus.data.repository

import android.content.Context
import com.example.weatherplus.data.local.room.FavoriteCityDao
import com.example.weatherplus.data.local.room.FavoriteCityEntity
import com.example.weatherplus.data.local.room.WeatherAlertDao
import com.example.weatherplus.data.local.room.WeatherAlertEntity
import com.example.weatherplus.data.local.room.WeatherDatabase
import com.example.weatherplus.data.local.room.WeatherHistoryDao
import com.example.weatherplus.data.local.room.WeatherHistoryEntity
import com.example.weatherplus.data.local.sqlite.RecentSearchDbHelper
import com.example.weatherplus.data.local.sqlite.RecentSearchItem
import com.example.weatherplus.data.remote.GeocodingResult
import com.example.weatherplus.data.remote.NetworkModule
import com.example.weatherplus.data.remote.WeatherForecastResponse
import com.example.weatherplus.data.remote.mapWeatherCodeToDescription
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class CityWeatherBundle(
    val city: GeocodingResult,
    val forecast: WeatherForecastResponse
)

class WeatherRepository(
    context: Context,
    private val favoriteCityDao: FavoriteCityDao = WeatherDatabase.getInstance(context).favoriteCityDao(),
    private val weatherHistoryDao: WeatherHistoryDao = WeatherDatabase.getInstance(context).weatherHistoryDao(),
    private val weatherAlertDao: WeatherAlertDao = WeatherDatabase.getInstance(context).weatherAlertDao(),
    private val recentSearchDbHelper: RecentSearchDbHelper = RecentSearchDbHelper(context)
) {

    // --- Villes favorites (Room) ---
    fun observeFavorites(): Flow<List<FavoriteCityEntity>> = favoriteCityDao.observeFavorites()

    suspend fun getFavoritesOnce(): List<FavoriteCityEntity> = withContext(Dispatchers.IO) {
        favoriteCityDao.getFavoritesOnce()
    }

    suspend fun addOrUpdateFavorite(city: FavoriteCityEntity): Long = withContext(Dispatchers.IO) {
        favoriteCityDao.insertFavorite(city)
    }

    suspend fun updateFavorite(city: FavoriteCityEntity) = withContext(Dispatchers.IO) {
        favoriteCityDao.updateFavorite(city)
    }

    suspend fun removeFavorite(city: FavoriteCityEntity) = withContext(Dispatchers.IO) {
        favoriteCityDao.deleteFavorite(city)
    }

    // --- Historique météo (Room) ---
    fun observeHistory(): Flow<List<WeatherHistoryEntity>> = weatherHistoryDao.observeHistory()

    suspend fun recordWeatherHistory(item: WeatherHistoryEntity): Long = withContext(Dispatchers.IO) {
        weatherHistoryDao.insertHistory(item)
    }

    suspend fun clearWeatherHistory() = withContext(Dispatchers.IO) {
        weatherHistoryDao.clearHistory()
    }

    // --- Alertes météo (Room) ---
    fun observeAlerts(): Flow<List<WeatherAlertEntity>> = weatherAlertDao.observeAlerts()

    suspend fun getEnabledAlertsOnce(): List<WeatherAlertEntity> = withContext(Dispatchers.IO) {
        weatherAlertDao.getEnabledAlertsOnce()
    }

    suspend fun addOrUpdateAlert(alert: WeatherAlertEntity): Long = withContext(Dispatchers.IO) {
        weatherAlertDao.insertAlert(alert)
    }

    suspend fun updateAlert(alert: WeatherAlertEntity) = withContext(Dispatchers.IO) {
        weatherAlertDao.updateAlert(alert)
    }

    suspend fun removeAlert(alert: WeatherAlertEntity) = withContext(Dispatchers.IO) {
        weatherAlertDao.deleteAlert(alert)
    }

    // --- Recherches récentes (SQLite) ---
    suspend fun saveRecentSearch(
        query: String,
        latitude: Double? = null,
        longitude: Double? = null
    ): Long = withContext(Dispatchers.IO) {
        recentSearchDbHelper.upsertRecentSearch(
            query = query,
            latitude = latitude,
            longitude = longitude
        )
    }

    suspend fun getRecentSearches(limit: Int = 10): List<RecentSearchItem> = withContext(Dispatchers.IO) {
        recentSearchDbHelper.getRecentSearches(limit = limit)
    }

    suspend fun clearRecentSearches() = withContext(Dispatchers.IO) {
        recentSearchDbHelper.clearRecentSearches()
    }

    // --- Réseau Open-Meteo ---
    suspend fun searchMatchingCities(query: String): List<GeocodingResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        NetworkModule.geocodingApi.searchCities(query = trimmed).results.orEmpty()
    }

    suspend fun fetchWeatherForCity(query: String): Result<CityWeatherBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = query.trim()
            require(trimmed.isNotEmpty()) { "Veuillez saisir un nom de ville" }

            val city = NetworkModule.geocodingApi.searchCities(query = trimmed)
                .results
                ?.firstOrNull()
                ?: error("Ville introuvable : $trimmed")

            val forecast = NetworkModule.weatherApi.getForecast(
                latitude = city.latitude,
                longitude = city.longitude
            )

            forecast.current?.let { current ->
                weatherHistoryDao.insertHistory(
                    WeatherHistoryEntity(
                        cityName = city.name,
                        latitude = city.latitude,
                        longitude = city.longitude,
                        temperature = current.temperature,
                        humidity = current.humidity,
                        pressure = current.pressure,
                        windSpeed = current.windSpeed,
                        weatherCode = current.weatherCode,
                        description = mapWeatherCodeToDescription(current.weatherCode),
                        consultedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            CityWeatherBundle(city = city, forecast = forecast)
        }
    }

    suspend fun fetchWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
        labelName: String = "Position actuelle"
    ): Result<CityWeatherBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val forecast = NetworkModule.weatherApi.getForecast(
                latitude = latitude,
                longitude = longitude
            )

            forecast.current?.let { current ->
                weatherHistoryDao.insertHistory(
                    WeatherHistoryEntity(
                        cityName = labelName,
                        latitude = latitude,
                        longitude = longitude,
                        temperature = current.temperature,
                        humidity = current.humidity,
                        pressure = current.pressure,
                        windSpeed = current.windSpeed,
                        weatherCode = current.weatherCode,
                        description = mapWeatherCodeToDescription(current.weatherCode),
                        consultedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            val city = GeocodingResult(
                name = labelName,
                latitude = latitude,
                longitude = longitude
            )
            CityWeatherBundle(city = city, forecast = forecast)
        }
    }
}