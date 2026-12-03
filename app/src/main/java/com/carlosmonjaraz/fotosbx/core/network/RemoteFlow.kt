package com.carlosmonjaraz.fotosbx.core.network

import com.carlosmonjaraz.fotosbx.core.network.exception.ThrowableToAppExceptionMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun <T> remoteFlow(
    exceptionMapper: ThrowableToAppExceptionMapper,
    call: suspend () -> T
): Flow<T> = flow {
    val result = try {
        call()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        throw exceptionMapper.map(exception)
    }
    emit(result)
}
