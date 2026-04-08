package com.example.evaluation_di3p3_kmp.data.repositories

import com.example.evaluation_di3p3_kmp.common.mapElement
import com.example.evaluation_di3p3_kmp.data.local.DataStore
import com.example.evaluation_di3p3_kmp.data.local.LocationDao
import com.example.evaluation_di3p3_kmp.data.local.entities.LocationEntity
import com.example.evaluation_di3p3_kmp.data.local.entities.toEntity
import com.example.evaluation_di3p3_kmp.data.local.entities.toModel
import com.example.evaluation_di3p3_kmp.data.remote.LocationApi
import com.example.evaluation_di3p3_kmp.data.remote.responses.LocationResponse
import com.example.evaluation_di3p3_kmp.domain.location.Location
import com.example.evaluation_di3p3_kmp.domain.location.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

private const val LOCATION_PREFS = "location_repository_prefs"
private const val KEY_NEXT_PAGE = "next_location_page"

/**
 * Concrete implementation of [LocationRepository].
 *
 * Fetch strategy — cache-first with remote fallback:
 * 1. [getLocations]: streams the local Room cache; if empty on first subscription,
 *    triggers [fetchNextPage] to populate it from the API.
 * 2. [loadNextPage]: always fetches the next remote page and appends to the cache.
 *    Stops when [DataStore] signals -1 (no more pages).
 * 3. [getLocationById]: reads from Room first; falls back to the API on a cache miss,
 *    persisting the result before returning.
 *
 * Two data sources are used explicitly:
 * - Remote: [LocationApi] (Ktor → Rick and Morty REST API)
 * - Local:  [LocationDao] (Room / SQLite)
 */
internal class LocationRepositoryImpl(
    private val dataStore: DataStore,
    private val locationApi: LocationApi,
    private val locationDao: LocationDao,
) : LocationRepository {

    override suspend fun getLocations(): Flow<List<Location>> =
        locationDao
            .getLocations()
            .mapElement(LocationEntity::toModel)
            .also { flow ->
                // If the local cache is empty, load the first remote page.
                if (flow.first().isEmpty()) fetchNextPage()
            }

    override suspend fun loadNextPage() = fetchNextPage()

    /**
     * Fetches the next page from the API and writes results into Room.
     *
     * Steps:
     * 1. Read the stored next-page number (null = first page, -1 = exhausted).
     * 2. If not exhausted, call the API for that page.
     * 3. Parse the `next` URL to extract the following page number; store -1 if absent.
     * 4. Map DTOs to entities and persist them.
     */
    private suspend fun fetchNextPage() {
        val page: Int? = dataStore.retrieveInt(KEY_NEXT_PAGE)

        // -1 means we already loaded all pages — nothing to do.
        if (page == -1) return

        val response = locationApi.getLocations(page)

        // Extract the next page number from the `next` URL (e.g. "?page=3" → 3).
        val nextPage = response.info.next
            ?.split("?page=")
            ?.last()
            ?.toIntOrNull()
            ?: -1

        dataStore.storeInto(KEY_NEXT_PAGE, nextPage)

        val entities = response.results.map(LocationResponse::toEntity)
        locationDao.insertAll(entities)
    }

    override suspend fun getLocationById(id: Int): Location {
        // Try the local cache first to avoid a network round-trip.
        val cached = locationDao.getLocationById(id)
        if (cached != null) return cached.toModel()

        // Cache miss: fetch from API, persist, then return.
        val remote = locationApi.getLocation(id)
            ?: throw Exception("Location $id not found.")

        val entity = remote.toEntity()
        locationDao.insert(entity)
        return entity.toModel()
    }
}
