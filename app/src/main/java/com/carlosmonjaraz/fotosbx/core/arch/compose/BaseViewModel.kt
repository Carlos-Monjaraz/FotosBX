package com.carlosmonjaraz.fotosbx.core.arch.compose

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

abstract class BaseViewModel<State : UiState, Event : UiEvent, Effect : UiEffect>(
    private val reducer: Reducer<State, Event, Effect>
) : ViewModel() {

    val state: StateFlow<State> get() = reducer.state

    val effect: Flow<Effect> get() = reducer.effect

    protected fun sendEvent(event: Event) {
        reducer.sendEvent(event)
    }

    override fun onCleared() {
        super.onCleared()
        reducer.onCleared()
    }
}
