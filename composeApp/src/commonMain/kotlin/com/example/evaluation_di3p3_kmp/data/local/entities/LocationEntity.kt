package com.example.evaluation_di3p3_kmp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.evaluation_di3p3_kmp.data.local.LocationDatabase
import com.example.evaluation_di3p3_kmp.data.remote.responses.LocationResponse
import com.example.evaluation_di3p3_kmp.domain.location.Location

/**
 * Room entity representing a cached location row in SQLite.
 *
 * Intentionally flat: no nested objects or foreign-key relations needed for
 * the list/detail use case. [residentCount] is derived at insert time from
 * the API's `residents` array size, avoiding the storage of raw URLs.
 */
@Entity(tableName = LocationDatabase.LOCATION_TABLE)
data class LocationEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residentCount: Int,
    val url: String,
    val created: String
)



/** Converts an API DTO to a storable entity, deriving [residentCount]. */
internal fun LocationResponse.toEntity() = LocationEntity(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residentCount = residents.size,
    url = url,
    created = created
)

/** Converts a cached entity to the Domain model. */
internal fun LocationEntity.toModel() = Location(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residentCount = residentCount,
    url = url,
    created = created
)
