package com.example.weatherplus.data.local.sqlite

data class RecentSearchItem(
    val id: Long,
    val query: String,
    val latitude: Double?,
    val longitude: Double?,
    val searchedAtMillis: Long
)
