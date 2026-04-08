package com.example.evaluation_di3p3_kmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

/**
 * Android entry point.
 *
 * Koin is initialised in [MainApplication] before this Activity is created.
 * The Activity simply requests the mobile layout (two-screen NavHost).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            App(isDesktop = false)
        }
    }
}
