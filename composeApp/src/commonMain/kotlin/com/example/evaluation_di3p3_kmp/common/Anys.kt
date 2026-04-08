package com.example.evaluation_di3p3_kmp.common

/** Wraps any non-null value into a single-element list. */
fun <T : Any> T.toList(): List<T> = listOf(this)

/**
 * Executes [block] and returns its result, or null if any exception is thrown.
 * Used for safe conversions (e.g. enum parsing) where failure should not crash.
 */
inline fun <T> tryOrNull(block: () -> T): T? = try {
    block()
} catch (_: Exception) {
    null
}
