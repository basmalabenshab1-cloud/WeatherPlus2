package com.example.weatherplus.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_cities")
data class FavoriteCityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val country: String? = null,
    val latitude: Double,
    val longitude: Double,
    val sortOrder: Int = 0,
    val lastTemperature: Double? = null,
    val lastWeatherCode: Int? = null,
    val lastDescription: String? = null
)
