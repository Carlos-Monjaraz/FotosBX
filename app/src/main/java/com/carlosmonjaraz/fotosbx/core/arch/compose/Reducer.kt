package com.carlosmonjaraz.fotosbx.core.arch.compose

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

abstract class Reducer<STATE : UiState, EVENT : UiEvent, EFFECT : UiEffect>(
    initialState: STATE,
    protected val scope: CoroutineScope
) {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<STATE> = _state.asStateFlow()

    private val _effect = Channel<EFFECT>(Channel.BUFFERED)
    val effect: Flow<EFFECT> = _effect.receiveAsFlow()

    fun sendEvent(event: EVENT) {
        reduce(_state.value, event)
    }

    protected fun setState(transform: (STATE) -> STATE) {
        _state.update(transform)
    }

    protected suspend fun setEffect(effect: EFFECT) {
        _effect.send(effect)
    }

    protected abstract fun reduce(oldState: STATE, event: EVENT)

    open fun onCleared() {
        scope.cancel()
    }
}

interface UiState

interface UiEvent

interface UiEffect
