package com.example.evaluation_di3p3_kmp.data.remote.responses

import kotlinx.serialization.Serializable

/**
 * DTO representing a location as returned by the Rick and Morty REST API.
 *
 * This class is internal to the data layer and must never leak into Domain
 * or Presentation. Use [toEntity] to convert to a storable entity.
 *
 * @property id Unique identifier.
 * @property name Human-readable name.
 * @property type Category of the location.
 * @property dimension Dimension or universe.
 * @property residents List of character URLs residing here.
 *   Stored as count in the entity to avoid polluting the domain with URLs.
 * @property url Canonical API URL for this location.
 * @property created ISO-8601 creation timestamp.
 */
@Serializable
internal data class LocationResponse(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<String>,
    val url: String,
    val created: String
)
