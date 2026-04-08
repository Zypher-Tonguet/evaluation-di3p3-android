package com.example.evaluation_di3p3_kmp.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "location_prefs")

/**
 * Android implementation of [DataStore] backed by Jetpack DataStore Preferences.
 *
 * Uses the [Context] extension `preferencesDataStore` delegate so that a single
 * DataStore instance is shared across the entire application lifecycle.
 */
class DataStoreImpl(private val context: Context) : DataStore {

    override suspend fun storeInto(key: String, data: Int?) {
        val prefKey = intPreferencesKey(key)
        context.dataStore.edit { prefs ->
            if (data == null) prefs.remove(prefKey) else prefs[prefKey] = data
        }
    }

    override suspend fun storeInto(key: String, data: String?) {
        val prefKey = stringPreferencesKey(key)
        context.dataStore.edit { prefs ->
            if (data == null) prefs.remove(prefKey) else prefs[prefKey] = data
        }
    }

    override suspend fun storeInto(key: String, data: Boolean?) {
        val prefKey = booleanPreferencesKey(key)
        context.dataStore.edit { prefs ->
            if (data == null) prefs.remove(prefKey) else prefs[prefKey] = data
        }
    }

    override suspend fun retrieveInt(key: String): Int? =
        context.dataStore.data.first()[intPreferencesKey(key)]

    override suspend fun retrieveString(key: String): String? =
        context.dataStore.data.first()[stringPreferencesKey(key)]

    override suspend fun retrieveBoolean(key: String): Boolean? =
        context.dataStore.data.first()[booleanPreferencesKey(key)]
}
