package com.carlosmonjaraz.fotosbx.core.arch.compose

import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

fun CoroutineDispatcherProviderContract.newReducerScope(): CoroutineScope =
    CoroutineScope(SupervisorJob() + mainDispatcher())
