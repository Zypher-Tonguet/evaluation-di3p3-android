package com.example.evaluation_di3p3_kmp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpCallValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json

/**
 * Platform-specific HTTP engine.
 *
 * expect/actual is the right tool here because the engine is intrinsically
 * tied to the runtime (OkHttp/CIO on Android, Java HttpClient on Desktop).
 * A Koin interface abstraction would not expose the correct engine APIs.
 */
expect val httpEngine: HttpClientEngine

/**
 * Builds and configures the shared Ktor [HttpClient].
 *
 * All platforms share the same plugin configuration; only the engine differs
 * through [httpEngine] (expect/actual).
 */
fun createHttpClient(
    baseUrl: String,
    engine: HttpClientEngine = httpEngine
): HttpClient = HttpClient(engine) {

    defaultRequest { url(baseUrl) }

    install(ContentNegotiation) {
        json()
    }

    install(HttpTimeout) {
        connectTimeoutMillis = 15_000
        socketTimeoutMillis = 15_000
        requestTimeoutMillis = 15_000
    }

    install(HttpCallValidator) {
        validateResponse { response ->
            when (response.status.value) {
                HttpStatusCode.Forbidden.value -> throw HttpException.ForbiddenAccess
                in 500..599 -> throw HttpException.InternalServerError
            }
        }
    }
}

/** Asserts that the response status is one of the accepted [codes]. */
fun HttpResponse.accept(vararg codes: HttpStatusCode) = when (status) {
    in codes -> this
    else -> throw HttpException.NotAccepted
}

sealed class HttpException(override val message: String) : Exception() {
    object NotAccepted : HttpException("Http status code not accepted.")
    object ForbiddenAccess : HttpException("Forbidden access.")
    object InternalServerError : HttpException("Internal server error.")
}
