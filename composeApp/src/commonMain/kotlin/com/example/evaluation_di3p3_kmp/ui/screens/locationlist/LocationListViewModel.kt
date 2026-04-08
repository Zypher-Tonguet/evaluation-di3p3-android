package com.example.evaluation_di3p3_kmp.ui.screens.locationlist

import com.example.evaluation_di3p3_kmp.domain.location.Location
import com.example.evaluation_di3p3_kmp.domain.location.LocationRepository
import com.example.evaluation_di3p3_kmp.ui.core.Destination
import com.example.evaluation_di3p3_kmp.ui.core.ViewModel
import org.koin.core.component.inject



data class LocationListState(
    val isLoading: Boolean = true,
    val locations: List<Location> = emptyList(),
    val error: String? = null
)

sealed interface LocationListAction {
    /** The user tapped a location card. */
    data class SelectLocation(val location: Location) : LocationListAction

    /** The list reached its last visible item — request next page. */
    object ReachedListEnd : LocationListAction
}



class LocationListViewModel : ViewModel<LocationListState>(LocationListState()) {

    private val locationRepository: LocationRepository by inject()

    init {
        collectData(source = { locationRepository.getLocations() }) {
            onSuccess { locations ->
                updateState { copy(locations = locations, isLoading = false, error = null) }
            }
            onFailure { error ->
                updateState { copy(isLoading = false, error = error.message ?: error.toString()) }
            }
        }
    }

    fun handleAction(action: LocationListAction) {
        when (action) {
            is LocationListAction.SelectLocation -> navigateToDetail(action.location)
            LocationListAction.ReachedListEnd -> loadNextPage()
        }
    }

    private fun navigateToDetail(location: Location) =
        sendEvent(Destination.LocationDetail(location.id.toString()))

    private fun loadNextPage() =
        fetchData(source = locationRepository::loadNextPage) {
            onFailure { error ->
                updateState { copy(error = error.message ?: error.toString()) }
            }
        }
}
