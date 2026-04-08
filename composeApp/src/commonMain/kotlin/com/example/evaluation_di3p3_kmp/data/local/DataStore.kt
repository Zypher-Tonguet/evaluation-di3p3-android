package com.example.evaluation_di3p3_kmp.data.local

/**
 * Platform-agnostic key-value store contract.
 *
 * Android implementation uses Jetpack DataStore Preferences.
 * JVM/Desktop implementation uses java.util.prefs.Preferences.
 *
 * Kept in commonMain so that [LocationRepositoryImpl] can read/write
 * pagination state without knowing the underlying storage mechanism.
 */
interface DataStore {
    suspend fun storeInto(key: String, data: Int?)
    suspend fun storeInto(key: String, data: String?)
    suspend fun storeInto(key: String, data: Boolean?)

    suspend fun retrieveInt(key: String): Int?
    suspend fun retrieveString(key: String): String?
    suspend fun retrieveBoolean(key: String): Boolean?
}
