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
