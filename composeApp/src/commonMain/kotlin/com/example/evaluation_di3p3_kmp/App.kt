package com.example.evaluation_di3p3_kmp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import org.koin.compose.KoinContext
import com.example.evaluation_di3p3_kmp.ui.core.Destination
import com.example.evaluation_di3p3_kmp.ui.core.composable
import com.example.evaluation_di3p3_kmp.ui.desktop.DesktopApp
import com.example.evaluation_di3p3_kmp.ui.screens.locationdetail.LocationDetailScreen
import com.example.evaluation_di3p3_kmp.ui.screens.locationlist.LocationListScreen

/**
 * Root composable for both platforms.
 *
 * [isDesktop] is injected by each platform entry point:
 * - Android [MainActivity] → `isDesktop = false` → NavHost with two screens.
 * - JVM [main.kt]          → `isDesktop = true`  → Single-window master-detail.
 *
 * The split between layouts is a Presentation concern, not a platform one.
 * expect/actual is therefore not used here — a simple parameter achieves
 * the same result without coupling the layout decision to the build system.
 */
@Composable
fun App(isDesktop: Boolean = false) {
    MaterialTheme {
        KoinContext {
            if (isDesktop) {
                DesktopApp()
            } else {
                MobileApp()
            }
        }
    }
}

/**
 * Mobile navigation graph.
 *
 * Centralized navigation: all route registrations live here, not scattered
 * across individual screen composables. Each screen receives the NavController
 * and delegates its own navigation events back to the ViewModel.
 */
@Composable
private fun MobileApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destination.LocationList.route
    ) {
        composable(Destination.LocationList) {
            LocationListScreen(navController = navController)
        }

        composable(Destination.LocationDetail()) { backStack ->
            LocationDetailScreen(
                navController = navController,
                id = backStack.arguments?.getInt("locationId") ?: -1
            )
        }
    }
}
