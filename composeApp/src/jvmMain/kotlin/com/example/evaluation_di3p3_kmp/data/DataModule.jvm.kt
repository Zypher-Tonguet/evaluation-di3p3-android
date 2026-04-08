package com.example.evaluation_di3p3_kmp.data

import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import com.example.evaluation_di3p3_kmp.data.local.DataStore
import com.example.evaluation_di3p3_kmp.data.local.DataStoreImpl
import com.example.evaluation_di3p3_kmp.data.local.LocationDatabase
import com.example.evaluation_di3p3_kmp.sound.SoundManager
import java.io.File

actual val databaseBuilderModule: Module
    get() = module {
        single<RoomDatabase.Builder<LocationDatabase>> {
            val dbFile = File(System.getProperty("java.io.tmpdir"), "locations.db")
            Room.databaseBuilder<LocationDatabase>(name = dbFile.absolutePath)
        }
    }

actual val dataStoreModule: Module
    get() = module {
        single<DataStore> { DataStoreImpl() }

        /** JVM SoundManager needs no Context — trivial construction. */
        single<SoundManager> { SoundManager() }
    }
