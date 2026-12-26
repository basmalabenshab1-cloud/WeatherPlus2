package com.example.weatherplus.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherHistoryDao {
    @Query("SELECT * FROM weather_history ORDER BY consultedAtMillis DESC")
    fun observeHistory(): Flow<List<WeatherHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: WeatherHistoryEntity): Long

    @Query("DELETE FROM weather_history")
    suspend fun clearHistory()
}
