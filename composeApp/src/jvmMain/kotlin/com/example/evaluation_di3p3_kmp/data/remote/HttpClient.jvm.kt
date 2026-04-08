package com.example.evaluation_di3p3_kmp.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.java.Java

/** JVM/Desktop HTTP engine — Java's built-in HttpClient (Java 11+). */
actual val httpEngine: HttpClientEngine
    get() = Java.create()
