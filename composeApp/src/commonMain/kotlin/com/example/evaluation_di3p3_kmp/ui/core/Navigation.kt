package com.example.evaluation_di3p3_kmp.ui.core

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.Navigator
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

/**
 * Sealed hierarchy of all navigable destinations in the mobile app.
 *
 * Each destination encapsulates its route template and argument declarations,
 * so the rest of the codebase never manipulates raw strings.
 */
sealed class Destination(
    val route: String,
    val arguments: List<NamedNavArgument> = emptyList()
) {
    /** Location list — the app's start destination. */
    object LocationList : Destination(route = "locationList")

    /** Location detail — receives the clicked location's id. */
    class LocationDetail(locationId: String = "{locationId}") : Destination(
        route = "locationDetail/$locationId",
        arguments = listOf(navArgument("locationId") { type = NavType.IntType })
    )
}



/** Registers a composable route for the given [destination]. */
fun NavGraphBuilder.composable(
    destination: Destination,
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) = composable(
    route = destination.route,
    arguments = destination.arguments,
    deepLinks = deepLinks,
    content = content
)



/** Navigates to [destination] using its pre-built route string. */
fun NavController.navigate(
    destination: Destination,
    navOptions: NavOptions? = null,
    navigatorExtras: Navigator.Extras? = null
) = navigate(
    route = destination.route,
    navOptions = navOptions,
    navigatorExtras = navigatorExtras
)
