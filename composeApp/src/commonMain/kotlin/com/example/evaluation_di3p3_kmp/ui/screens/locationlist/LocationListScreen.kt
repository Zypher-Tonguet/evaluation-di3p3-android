package com.example.evaluation_di3p3_kmp.ui.screens.locationlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.evaluation_di3p3_kmp.domain.location.Location
import com.example.evaluation_di3p3_kmp.ui.core.composables.Screen


/**
 * Mobile screen: full-screen location list with navigation to detail.
 *
 * Delegates state and event handling to [LocationListViewModel]; the composable
 * itself contains zero business logic.
 */
@Composable
fun LocationListScreen(navController: NavController) {
    Screen(
        viewModel = viewModel { LocationListViewModel() },
        navController = navController
    ) { state, vm ->
        LocationListContent(
            state = state,
            onLocationClick = { vm.handleAction(LocationListAction.SelectLocation(it)) },
            onListEnd = { vm.handleAction(LocationListAction.ReachedListEnd) }
        )
    }
}


/**
 * Pure content composable — reused both by the mobile screen and the desktop
 * left panel. Receives callbacks instead of a NavController so it stays
 * decoupled from the navigation graph.
 */
@Composable
fun LocationListContent(
    state: LocationListState,
    onLocationClick: (Location) -> Unit,
    onListEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.isLoading -> CircularProgressIndicator()

            state.error != null -> Text(
                text = state.error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )

            state.locations.isEmpty() -> Text("No locations found.")

            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(state.locations) { index, location ->
                    LocationCard(
                        location = location,
                        onClick = { onLocationClick(location) }
                    )
                    HorizontalDivider()

                    // Request the next page when the last item becomes visible.
                    if (index == state.locations.lastIndex) {
                        onListEnd()
                    }
                }
            }
        }
    }
}


/**
 * A single row in the location list.
 *
 * Displays [Location.name] as the primary label and [Location.type] as subtitle.
 * Kept intentionally simple — the detail screen shows everything else.
 */
@Composable
fun LocationCard(
    location: Location,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier.clickable(onClick = onClick),
        headlineContent = {
            Text(text = location.name, fontWeight = FontWeight.SemiBold)
        },
        supportingContent = {
            Text(text = location.type, style = MaterialTheme.typography.bodySmall)
        },
        trailingContent = {
            Text(
                text = "${location.residentCount} residents",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    )
}
