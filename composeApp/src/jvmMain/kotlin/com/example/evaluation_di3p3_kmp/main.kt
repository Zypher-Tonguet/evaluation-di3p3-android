package com.example.evaluation_di3p3_kmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Evaluationdi3p3kmp",
    ) {
        App()
    }
}