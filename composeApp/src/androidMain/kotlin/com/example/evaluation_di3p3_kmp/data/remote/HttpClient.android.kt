package com.example.evaluation_di3p3_kmp.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO

/** Android HTTP engine — CIO (Coroutines I/O), lightweight and coroutine-friendly. */
actual val httpEngine: HttpClientEngine
    get() = CIO.create()
