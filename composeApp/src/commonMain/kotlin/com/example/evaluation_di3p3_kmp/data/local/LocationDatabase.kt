package com.example.evaluation_di3p3_kmp.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.evaluation_di3p3_kmp.data.local.entities.LocationEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [LocationEntity::class],
    version = 1,
    exportSchema = false
)
@ConstructedBy(LocationDatabaseConstructor::class)
abstract class LocationDatabase : RoomDatabase() {

    abstract fun locationDao(): LocationDao

    companion object {
        const val LOCATION_TABLE = "location_table"
    }
}

/**
 * Room generates the actual implementations at compile time via KSP.
 * The @Suppress annotation is required because the expect object has no
 * actual in commonMain — Room generates it per-platform.
 */
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object LocationDatabaseConstructor : RoomDatabaseConstructor<LocationDatabase> {
    override fun initialize(): LocationDatabase
}

/**
 * Builds a ready-to-use [LocationDatabase] from the platform-provided [builder].
 *
 * [BundledSQLiteDriver] ensures SQLite is available on every platform without
 * relying on the OS-level SQLite (which can differ between Android versions).
 */
fun buildLocationDatabase(
    builder: RoomDatabase.Builder<LocationDatabase>
): LocationDatabase = builder
    .addMigrations()
    .fallbackToDestructiveMigrationOnDowngrade(true)
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()
