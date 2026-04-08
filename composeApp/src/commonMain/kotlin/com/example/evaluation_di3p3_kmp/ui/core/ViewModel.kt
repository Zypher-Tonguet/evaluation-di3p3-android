package com.example.evaluation_di3p3_kmp.ui.core

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

/**
 * Base ViewModel for UDF/MVI screens.
 *
 * Exposes:
 * - [state]  : a [StateFlow] representing the current UI state (single source of truth).
 * - [events] : a one-shot channel for navigation or side-effect events.
 *
 * Subclasses call [updateState] to produce a new state and [sendEvent] to
 * trigger navigation. Business logic stays in the ViewModel; composables are
 * stateless renderers that emit actions via callbacks.
 */
open class ViewModel<State>(initialState: State) :
    androidx.lifecycle.ViewModel(), KoinComponent {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> get() = _state

    private val _events = Channel<Any>(Channel.BUFFERED)
    val events: Flow<Any> get() = _events.receiveAsFlow()

    /** Produces a new state atomically from the current one. */
    protected fun ViewModel<State>.updateState(block: State.() -> State) {
        _state.update { block(it) }
    }

    /** Sends a one-time event (e.g. a [Destination]) to the Screen composable. */
    protected fun ViewModel<State>.sendEvent(obj: Any) {
        viewModelScope.launch { _events.send(obj) }
    }

    /**
     * Subscribes to a [Flow]-producing suspend [source] and delivers results
     * through [onResult]. Runs on [Dispatchers.Default]; callbacks switch to Main.
     *
     * Typical usage: observing a Room Flow from a repository.
     */
    fun <T> androidx.lifecycle.ViewModel.collectData(
        source: suspend () -> Flow<T>,
        onResult: Result<T>.() -> Unit
    ) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                source().collect { value ->
                    launch(Dispatchers.Main) { onResult(Result.success(value)) }
                }
            } catch (ex: Throwable) {
                launch(Dispatchers.Main) { onResult(Result.failure(ex)) }
            }
        }
    }

    /**
     * Executes a one-shot suspend [source] and delivers the result through [onResult].
     *
     * Typical usage: fetching a detail record, triggering pagination.
     */
    fun <T> androidx.lifecycle.ViewModel.fetchData(
        source: suspend () -> T,
        onResult: Result<T>.() -> Unit
    ) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val value = source()
                launch(Dispatchers.Main) { onResult(Result.success(value)) }
            } catch (ex: Throwable) {
                launch(Dispatchers.Main) { onResult(Result.failure(ex)) }
            }
        }
    }
}
