package com.example.evaluation_di3p3_kmp

import android.app.Application
import org.koin.android.ext.koin.androidContext

/**
 * Custom [Application] entry point for Android.
 *
 * Initialises Koin before any Activity is created, providing the Android
 * [Context] so that data-layer modules (Room, DataStore, SoundManager)
 * can resolve their platform-specific dependencies.
 */
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MainApplication)
        }
    }
}
