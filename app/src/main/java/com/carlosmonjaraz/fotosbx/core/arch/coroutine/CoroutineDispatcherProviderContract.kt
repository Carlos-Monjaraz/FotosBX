package com.carlosmonjaraz.fotosbx.core.arch.coroutine

import kotlinx.coroutines.CoroutineDispatcher

interface CoroutineDispatcherProviderContract {
    fun mainDispatcher(): CoroutineDispatcher
    fun ioDispatcher(): CoroutineDispatcher
    fun defaultDispatcher(): CoroutineDispatcher
}
