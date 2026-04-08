package com.example.evaluation_di3p3_kmp.domain.location

import kotlinx.coroutines.flow.Flow

/**
 * Contract for accessing location data.
 *
 * Defined in the Domain layer so that neither the Presentation nor the
 * Data layer can introduce coupling in the wrong direction.
 * The Data layer provides the implementation; the Presentation layer
 * depends only on this interface.
 */
interface LocationRepository {

    /**
     * Returns a live stream of the cached location list.
     *
     * On first subscription, triggers a remote fetch if the local cache
     * is empty. Emits a new list every time the cache is updated.
     */
    suspend fun getLocations(): Flow<List<Location>>

    /**
     * Fetches the next page of locations from the remote API and persists
     * the results into the local cache.
     *
     * No-op when there are no more pages to load (last page reached).
     */
    suspend fun loadNextPage()

    /**
     * Returns the full details of a single location by its [id].
     *
     * Tries the local cache first; falls back to a remote fetch and
     * persists the result before returning.
     *
     * @throws Exception if the location cannot be found locally or remotely.
     */
    suspend fun getLocationById(id: Int): Location
}
