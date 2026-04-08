package com.example.evaluation_di3p3_kmp.domain.location

/**
 * Business model representing a location in the Rick and Morty universe.
 *
 * This class belongs to the Domain layer and has zero dependencies on
 * infrastructure (no Ktor, no Room, no Compose).
 *
 * @property id Unique identifier of the location.
 * @property name Human-readable name (e.g. "Earth (C-137)").
 * @property type Category of the location (e.g. "Planet", "Space station").
 * @property dimension Dimension or universe where the location exists.
 * @property residentCount Number of characters known to reside here.
 *   Derived from the `residents` list in the API response — stored as a count
 *   to avoid leaking URL strings into the domain.
 * @property url Canonical API URL for this location.
 * @property created ISO-8601 timestamp of the record's creation.
 */
data class Location(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residentCount: Int,
    val url: String,
    val created: String
)
