package com.example.evaluation_di3p3_kmp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.evaluation_di3p3_kmp.data.local.entities.LocationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for CRUD operations on cached locations.
 *
 * Returns a [Flow] from [getLocations] so the Presentation layer can
 * observe updates reactively without polling.
 */
@Dao
interface LocationDao {

    /** Emits the full cached list every time a write occurs on the table. */
    @Query("SELECT * FROM ${LocationDatabase.LOCATION_TABLE} ORDER BY id ASC")
    fun getLocations(): Flow<List<LocationEntity>>

    /** Returns a single cached location, or null if not found. */
    @Query("SELECT * FROM ${LocationDatabase.LOCATION_TABLE} WHERE id = :id LIMIT 1")
    suspend fun getLocationById(id: Int): LocationEntity?

    /** Inserts or replaces to handle re-fetched pages gracefully. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<LocationEntity>)

    /** Inserts or replaces a single location (used on detail fetch). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: LocationEntity)
}
