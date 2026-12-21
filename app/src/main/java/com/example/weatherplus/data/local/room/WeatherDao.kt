package com.example.weatherplus.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteCityDao {
    @Query("SELECT * FROM favorite_cities ORDER BY sortOrder ASC, id ASC")
    fun observeFavorites(): Flow<List<FavoriteCityEntity>>

    @Query("SELECT * FROM favorite_cities ORDER BY sortOrder ASC, id ASC")
    suspend fun getFavoritesOnce(): List<FavoriteCityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(city: FavoriteCityEntity): Long

    @Update
    suspend fun updateFavorite(city: FavoriteCityEntity)

    @Delete
    suspend fun deleteFavorite(city: FavoriteCityEntity)
}

@Dao
interface WeatherHistoryDao {
    @Query("SELECT * FROM weather_history ORDER BY consultedAtMillis DESC")
    fun observeHistory(): Flow<List<WeatherHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: WeatherHistoryEntity): Long

    @Query("DELETE FROM weather_history")
    suspend fun clearHistory()
}

@Dao
interface WeatherAlertDao {
    @Query("SELECT * FROM weather_alerts ORDER BY id DESC")
    fun observeAlerts(): Flow<List<WeatherAlertEntity>>

    @Query("SELECT * FROM weather_alerts WHERE isEnabled = 1")
    suspend fun getEnabledAlertsOnce(): List<WeatherAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: WeatherAlertEntity): Long

    @Update
    suspend fun updateAlert(alert: WeatherAlertEntity)

    @Delete
    suspend fun deleteAlert(alert: WeatherAlertEntity)
}