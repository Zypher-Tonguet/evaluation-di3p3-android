package com.example.evaluation_di3p3_kmp.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Transforms each element in a list emitted by a [Flow].
 *
 * Applies [transform] to every item of every list, producing a new Flow
 * of transformed lists. Useful for mapping database entities to domain models
 * without collecting the flow manually.
 */
inline fun <T, R> Flow<List<T>>.mapElement(
    crossinline transform: suspend (value: T) -> R
): Flow<List<R>> = this.map { list ->
    list.map { element -> transform(element) }
}
