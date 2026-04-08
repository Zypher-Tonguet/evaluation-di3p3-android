package com.example.evaluation_di3p3_kmp.data

import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module
import com.example.evaluation_di3p3_kmp.data.local.DataStore
import com.example.evaluation_di3p3_kmp.data.local.LocationDao
import com.example.evaluation_di3p3_kmp.data.local.LocationDatabase
import com.example.evaluation_di3p3_kmp.data.local.buildLocationDatabase
import com.example.evaluation_di3p3_kmp.data.remote.LocationApi
import com.example.evaluation_di3p3_kmp.data.remote.createHttpClient
import com.example.evaluation_di3p3_kmp.data.repositories.LocationRepositoryImpl
import com.example.evaluation_di3p3_kmp.domain.location.LocationRepository

private const val RM_API_BASE_URL = "https://rickandmortyapi.com/api/"

/**
 * Platform-specific Room database builder.
 *
 * expect/actual is required here because Room needs a platform Context on
 * Android (to resolve the database file path) and a plain file path on JVM.
 * A Koin-only interface would not expose the RoomDatabase.Builder API.
 */
expect val databaseBuilderModule: Module

/**
 * Platform-specific DataStore implementation.
 *
 * Android → Jetpack DataStore Preferences (needs Context).
 * JVM    → java.util.prefs.Preferences (no Context needed).
 */
expect val dataStoreModule: Module

/** Ktor HttpClient wired to the Rick and Morty API base URL. */
val remoteModule = module {
    single<HttpClient> { createHttpClient(baseUrl = RM_API_BASE_URL) }
    single { LocationApi(get()) }
}

/** Room database and DAO bindings. */
val databaseModule = module {
    single<LocationDatabase> { buildLocationDatabase(get()) }
    single<LocationDao> { get<LocationDatabase>().locationDao() }
}

/** Repository binding — binds the interface to the concrete implementation. */
val repositoriesModule = module {
    single<LocationRepository> {
        LocationRepositoryImpl(
            dataStore = get<DataStore>(),
            locationApi = get(),
            locationDao = get()
        )
    }
}
