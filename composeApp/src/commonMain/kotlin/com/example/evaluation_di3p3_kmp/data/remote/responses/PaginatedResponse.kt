package com.example.evaluation_di3p3_kmp.data.remote.responses

import kotlinx.serialization.Serializable

/**
 * Generic wrapper for paginated API responses.
 *
 * @param T Type of the items in the current page.
 * @property info Pagination metadata (total count, page count, next/prev links).
 * @property results List of items for the current page.
 */
@Serializable
internal data class PaginatedResponse<T>(
    val info: PaginatedInfo,
    val results: List<T>
)

/**
 * Pagination metadata returned alongside every paginated endpoint.
 *
 * @property count Total number of items across all pages.
 * @property pages Total number of pages.
 * @property next URL of the next page, or null on the last page.
 * @property prev URL of the previous page, or null on the first page.
 */
@Serializable
internal data class PaginatedInfo(
    val count: Int,
    val pages: Int,
    val next: String?,
    val prev: String?
)
