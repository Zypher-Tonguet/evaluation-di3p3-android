package com.example.evaluation_di3p3_kmp.ui.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evaluation_di3p3_kmp.ui.screens.locationdetail.LocationDetailContent
import com.example.evaluation_di3p3_kmp.ui.screens.locationdetail.LocationDetailViewModel
import com.example.evaluation_di3p3_kmp.ui.screens.locationlist.LocationListAction
import com.example.evaluation_di3p3_kmp.ui.screens.locationlist.LocationListContent
import com.example.evaluation_di3p3_kmp.ui.screens.locationlist.LocationListViewModel

/**
 * Desktop entry point — master-detail layout rendered in a single window.
 *
 * Architecture:
 * - Left panel  (1/3 width) : location list, backed by [LocationListViewModel].
 * - Right panel (2/3 width) : location detail, backed by [LocationDetailViewModel].
 * - Selection is passed from the list ViewModel to the detail ViewModel via a
 *   direct `loadLocation` call; no shared state or singleton is needed.
 *
 * The split between the two panels is intentional: each ViewModel owns its
 * own scope and lifecycle, matching the UDF principle of isolated state machines.
 * A [VerticalDivider] separates both panels visually.
 */
@Composable
fun DesktopApp() {
    val listViewModel = viewModel { LocationListViewModel() }
    val detailViewModel = viewModel { LocationDetailViewModel() }

    val listState by listViewModel.state.collectAsState()
    val detailState by detailViewModel.state.collectAsState()

    Row(modifier = Modifier.fillMaxSize()) {


        Column(modifier = Modifier.weight(1f)) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "Locations",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            LocationListContent(
                state = listState,
                onLocationClick = { location ->
                    // Override default navigation: instead of pushing a new screen,
                    // pass the id directly to the detail ViewModel.
                    detailViewModel.loadLocation(location.id)
                },
                onListEnd = {
                    listViewModel.handleAction(LocationListAction.ReachedListEnd)
                }
            )
        }

        VerticalDivider()

        Column(modifier = Modifier.weight(2f)) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "Detail",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // No back button in the desktop detail panel — navigation is implicit
            // (clicking a different row replaces the detail content in place).
            LocationDetailContent(
                state = detailState,
                showBackButton = false
            )
        }
    }
}
