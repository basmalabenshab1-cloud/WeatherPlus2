package com.example.weatherplus.data.local.sqlite

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class RecentSearchItem(
    val id: Long,
    val query: String,
    val latitude: Double?,
    val longitude: Double?,
    val searchedAtMillis: Long
)

class RecentSearchDbHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableSql = """
            CREATE TABLE $TABLE_RECENT_SEARCHES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_QUERY TEXT NOT NULL UNIQUE,
                $COL_LATITUDE REAL,
                $COL_LONGITUDE REAL,
                $COL_SEARCHED_AT INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableSql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECENT_SEARCHES")
        onCreate(db)
    }

    fun upsertRecentSearch(
        query: String,
        latitude: Double? = null,
        longitude: Double? = null,
        searchedAtMillis: Long = System.currentTimeMillis()
    ): Long {
        val cleanedQuery = query.trim()
        if (cleanedQuery.isEmpty()) return -1L

        val values = ContentValues().apply {
            put(COL_QUERY, cleanedQuery)
            put(COL_LATITUDE, latitude)
            put(COL_LONGITUDE, longitude)
            put(COL_SEARCHED_AT, searchedAtMillis)
        }

        return writableDatabase.insertWithOnConflict(
            TABLE_RECENT_SEARCHES,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getRecentSearches(limit: Int = 10): List<RecentSearchItem> {
        val results = mutableListOf<RecentSearchItem>()
        val cursor = readableDatabase.query(
            TABLE_RECENT_SEARCHES,
            arrayOf(COL_ID, COL_QUERY, COL_LATITUDE, COL_LONGITUDE, COL_SEARCHED_AT),
            null,
            null,
            null,
            null,
            "$COL_SEARCHED_AT DESC",
            limit.toString()
        )

        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(COL_ID)
            val queryIdx = it.getColumnIndexOrThrow(COL_QUERY)
            val latIdx = it.getColumnIndexOrThrow(COL_LATITUDE)
            val lonIdx = it.getColumnIndexOrThrow(COL_LONGITUDE)
            val timeIdx = it.getColumnIndexOrThrow(COL_SEARCHED_AT)

            while (it.moveToNext()) {
                results.add(
                    RecentSearchItem(
                        id = it.getLong(idIdx),
                        query = it.getString(queryIdx),
                        latitude = if (it.isNull(latIdx)) null else it.getDouble(latIdx),
                        longitude = if (it.isNull(lonIdx)) null else it.getDouble(lonIdx),
                        searchedAtMillis = it.getLong(timeIdx)
                    )
                )
            }
        }
        return results
    }

    fun clearRecentSearches() {
        writableDatabase.delete(TABLE_RECENT_SEARCHES, null, null)
    }

    companion object {
        private const val DATABASE_NAME = "recent_searches.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_RECENT_SEARCHES = "recent_searches"
        private const val COL_ID = "id"
        private const val COL_QUERY = "search_query"
        private const val COL_LATITUDE = "latitude"
        private const val COL_LONGITUDE = "longitude"
        private const val COL_SEARCHED_AT = "searched_at_millis"
    }
}