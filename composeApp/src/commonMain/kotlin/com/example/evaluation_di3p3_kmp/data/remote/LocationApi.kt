package com.example.evaluation_di3p3_kmp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import com.example.evaluation_di3p3_kmp.data.remote.responses.LocationResponse
import com.example.evaluation_di3p3_kmp.data.remote.responses.PaginatedResponse

/**
 * Remote data source for the /location endpoint.
 *
 * Wraps Ktor calls and translates HTTP-level concerns (status codes, body
 * deserialization) into typed results. Does not apply any business logic.
 */
internal class LocationApi(private val client: HttpClient) {

    /**
     * Fetches a page of locations from the API.
     *
     * @param page Page number to load. Null fetches the first page (default API behaviour).
     * @return A paginated response containing a list of [LocationResponse].
     * @throws HttpException if the status code is not 200 OK.
     */
    suspend fun getLocations(page: Int? = null): PaginatedResponse<LocationResponse> =
        client.get("location/") {
            if (page != null) {
                url { parameter("page", page) }
            }
        }
            .accept(HttpStatusCode.OK)
            .body()

    /**
     * Fetches the details of a single location by its [id].
     *
     * @return The [LocationResponse] or null if the server returns no body.
     * @throws HttpException if the status code is not 200 OK.
     */
    suspend fun getLocation(id: Int): LocationResponse? =
        client.get("location/$id")
            .accept(HttpStatusCode.OK)
            .body()
}
