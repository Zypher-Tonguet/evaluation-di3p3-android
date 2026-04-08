package com.example.evaluation_di3p3_kmp.data.local

import java.util.prefs.Preferences

/**
 * JVM/Desktop implementation of [DataStore] backed by [java.util.prefs.Preferences].
 *
 * Stores key-value pairs in the OS-level user preferences (registry on Windows,
 * ~/.java/.userPrefs on Linux/Mac). No external dependency is needed.
 */
class DataStoreImpl : DataStore {

    private val prefs: Preferences =
        Preferences.userRoot().node("com.example.evaluation_di3p3_kmp.prefs")

    override suspend fun storeInto(key: String, data: Int?) {
        if (data == null) prefs.remove(key) else prefs.putInt(key, data)
    }

    override suspend fun storeInto(key: String, data: String?) {
        if (data == null) prefs.remove(key) else prefs.put(key, data)
    }

    override suspend fun storeInto(key: String, data: Boolean?) {
        if (data == null) prefs.remove(key) else prefs.putBoolean(key, data)
    }

    override suspend fun retrieveInt(key: String): Int? =
        if (prefs.get(key, null) != null) prefs.getInt(key, 0) else null

    override suspend fun retrieveString(key: String): String? =
        prefs.get(key, null)

    override suspend fun retrieveBoolean(key: String): Boolean? =
        if (prefs.get(key, null) != null) prefs.getBoolean(key, false) else null
}
