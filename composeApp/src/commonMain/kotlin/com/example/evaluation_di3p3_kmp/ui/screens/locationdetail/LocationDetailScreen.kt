package com.example.evaluation_di3p3_kmp.ui.screens.locationdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.evaluation_di3p3_kmp.domain.location.Location
import com.example.evaluation_di3p3_kmp.ui.core.composables.Screen


/**
 * Mobile screen: full-screen detail for a single location.
 *
 * Receives the location [id] from the navigation back-stack and delegates
 * loading to [LocationDetailViewModel].
 */
@Composable
fun LocationDetailScreen(navController: NavController, id: Int) {
    val vm = viewModel { LocationDetailViewModel() }

    LaunchedEffect(id) { vm.loadLocation(id) }

    Screen(
        viewModel = vm,
        navController = navController,
        onEvent = { _, viewModel, event ->
            if (event is LocationDetailAction.NavigateBack) navController.popBackStack()
        }
    ) { state, viewModel ->
        LocationDetailContent(
            state = state,
            onBackClick = { viewModel.handleAction(LocationDetailAction.NavigateBack) }
        )
    }
}


/**
 * Pure content composable shared between the mobile screen and the desktop detail panel.
 *
 * On mobile, wraps the content in a [Scaffold] with a [TopAppBar] so the back
 * button is always rendered in the correct Material3 slot above the content.
 * On desktop ([showBackButton] = false), renders the content directly without
 * a top bar — the desktop layout handles its own header.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailContent(
    state: LocationDetailState,
    onBackClick: (() -> Unit)? = null,
    showBackButton: Boolean = onBackClick != null,
    modifier: Modifier = Modifier
) {
    if (showBackButton && onBackClick != null) {

        Scaffold(
            modifier = modifier,
            topBar = {
                TopAppBar(
                    title = { Text("Location detail") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            DetailStateContent(
                state = state,
                modifier = Modifier.padding(innerPadding)
            )
        }
    } else {
        // Desktop: no top bar, content fills the panel directly.
        DetailStateContent(state = state, modifier = modifier)
    }
}


@Composable
private fun DetailStateContent(
    state: LocationDetailState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            is LocationDetailState.Empty ->
                Text("Select a location to see its details.")

            is LocationDetailState.Loading ->
                CircularProgressIndicator()

            is LocationDetailState.Error ->
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )

            is LocationDetailState.Loaded ->
                LocationDetailBody(location = state.location)
        }
    }
}


/**
 * Displays the full information of a [Location].
 *
 * Required fields per the evaluation:
 * - name, type, dimension, resident count (derived from `residents`)
 *
 * Additionally shows url and created for completeness.
 */
@Composable
private fun LocationDetailBody(location: Location) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = location.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        DetailRow(label = "Type", value = location.type)
        DetailRow(label = "Dimension", value = location.dimension.ifBlank { "Unknown" })

        DetailRow(label = "Residents", value = "${location.residentCount} known residents")

        HorizontalDivider()

        DetailRow(label = "Created", value = location.created.take(10))
        DetailRow(
            label = "URL",
            value = location.url,
            valueStyle = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge
) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = value, style = valueStyle)
    }
}
