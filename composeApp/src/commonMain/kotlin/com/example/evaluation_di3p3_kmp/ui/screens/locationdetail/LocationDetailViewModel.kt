package com.example.evaluation_di3p3_kmp.ui.screens.locationdetail

import com.example.evaluation_di3p3_kmp.domain.location.Location
import com.example.evaluation_di3p3_kmp.domain.location.LocationRepository
import com.example.evaluation_di3p3_kmp.sound.SoundManager
import com.example.evaluation_di3p3_kmp.ui.core.ViewModel
import org.koin.core.component.inject


sealed interface LocationDetailState {
    /** No location selected yet (initial desktop state). */
    object Empty : LocationDetailState

    /** Loading the requested location. */
    object Loading : LocationDetailState

    /** Location successfully loaded. */
    data class Loaded(val location: Location) : LocationDetailState

    /** Something went wrong fetching the location. */
    data class Error(val message: String) : LocationDetailState
}

sealed interface LocationDetailAction {
    /** The user pressed the system back button. */
    object NavigateBack : LocationDetailAction
}


class LocationDetailViewModel : ViewModel<LocationDetailState>(LocationDetailState.Empty) {

    private val locationRepository: LocationRepository by inject()

    /**
     * Injected [SoundManager] — plays a tone when the detail is opened.
     *
     * The actual implementation is platform-specific (expect/actual):
     * - Android: AudioTrack sine tone
     * - Desktop: javax.sound.sampled Clip
     */
    private val soundManager: SoundManager by inject()

    /**
     * Loads the location identified by [id] and plays the confirmation sound.
     *
     * Called from:
     * - Mobile: [LocationDetailScreen] on first composition.
     * - Desktop: [DesktopApp] whenever the user selects a different location.
     */
    fun loadLocation(id: Int) {
        updateState { LocationDetailState.Loading }

        fetchData(source = { locationRepository.getLocationById(id) }) {
            onSuccess { location ->
                updateState { LocationDetailState.Loaded(location) }
                soundManager.playLocationSelected()
            }
            onFailure { error ->
                updateState { LocationDetailState.Error(error.message ?: error.toString()) }
            }
        }
    }

    fun handleAction(action: LocationDetailAction) {
        when (action) {
            LocationDetailAction.NavigateBack -> sendEvent(action)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
