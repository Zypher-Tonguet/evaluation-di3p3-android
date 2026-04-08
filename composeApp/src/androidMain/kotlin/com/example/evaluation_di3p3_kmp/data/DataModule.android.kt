package com.example.evaluation_di3p3_kmp.data

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import com.example.evaluation_di3p3_kmp.data.local.DataStore
import com.example.evaluation_di3p3_kmp.data.local.DataStoreImpl
import com.example.evaluation_di3p3_kmp.data.local.LocationDatabase
import com.example.evaluation_di3p3_kmp.extensions.createSoundManager
import com.example.evaluation_di3p3_kmp.sound.SoundManager

actual val databaseBuilderModule: Module
    get() = module {
        single<RoomDatabase.Builder<LocationDatabase>> {
            val app = get<Application>()
            Room.databaseBuilder<LocationDatabase>(
                context = app,
                name = app.getDatabasePath("locations.db").absolutePath
            )
        }
    }

actual val dataStoreModule: Module
    get() = module {
        single<DataStore> { DataStoreImpl(get<Application>()) }

        /**
         * SoundManager is provided here (Android data module) because it needs
         * an Android [Context], obtained via the [createSoundManager] extension
         * defined in ContextExtensions.kt. This keeps the Context usage
         * confined to the platform-specific data module.
         */
        single<SoundManager> { get<Application>().createSoundManager() }
    }
