package com.example.weatherplus.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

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
