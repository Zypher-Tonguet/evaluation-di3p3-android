package com.example.evaluation_di3p3_kmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

/**
 * JVM/Desktop entry point.
 *
 * Initialises Koin (no Android Context needed on desktop), then opens a
 * window with the desktop master-detail layout.
 */
fun main() = application {
    initKoin()

    Window(
        onCloseRequest = ::exitApplication,
        title = "Rick & Morty — Locations",
    ) {
        App(isDesktop = true)
    }
}
