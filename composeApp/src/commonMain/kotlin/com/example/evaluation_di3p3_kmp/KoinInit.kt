package com.example.evaluation_di3p3_kmp

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import com.example.evaluation_di3p3_kmp.data.databaseBuilderModule
import com.example.evaluation_di3p3_kmp.data.databaseModule
import com.example.evaluation_di3p3_kmp.data.dataStoreModule
import com.example.evaluation_di3p3_kmp.data.remoteModule
import com.example.evaluation_di3p3_kmp.data.repositoriesModule

/**
 * Initialises the Koin dependency injection container.
 *
 * Called once at application startup — before any composable is rendered.
 * Android calls this from [MainApplication.onCreate]; Desktop calls it in [main].
 *
 * Module loading order reflects the dependency graph:
 * 1. Platform-specific builders (database builder, data store, sound manager)
 * 2. Infrastructure (HTTP client, Room database, DAOs)
 * 3. Repositories (bind interfaces to implementations)
 *
 * @param config Optional platform-specific configuration, e.g. `androidContext(...)`.
 */
fun initKoin(config: KoinAppDeclaration? = null) = startKoin {
    config?.invoke(this)
    modules(
        databaseBuilderModule,
        dataStoreModule,
        remoteModule,
        databaseModule,
        repositoriesModule
    )
}
