package com.carlosmonjaraz.fotosbx.core.arch.coroutine

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class CoroutineDispatcherProvider : CoroutineDispatcherProviderContract {

    override fun mainDispatcher(): CoroutineDispatcher = Dispatchers.Main.immediate

    override fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO

    override fun defaultDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
