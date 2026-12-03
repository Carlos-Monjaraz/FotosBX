package com.carlosmonjaraz.fotosbx.core.network

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.network.exception.ThrowableToAppExceptionMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class RemoteFlowTest {

    private val mapper = ThrowableToAppExceptionMapper()

    @Test
    fun `given a successful call, when collected, then emits its value and completes`() = runTest {
        remoteFlow(mapper) { 42 }.test {
            assertEquals(42, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `given a failing call, when collected, then emits the mapped AppException`() = runTest {
        remoteFlow(mapper) { throw IOException("no route to host") }.test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }

    @Test
    fun `given a cancelled call, when collected, then rethrows the cancellation untouched`() = runTest {
        val error = runCatching {
            remoteFlow(mapper) { throw CancellationException("cancelled") }.collect { }
        }.exceptionOrNull()

        assertTrue(error is CancellationException)
        assertFalse(error is AppException)
    }

    @Test
    fun `given a collector that fails, when collected, then its exception is not mapped as a remote error`() = runTest {
        val error = runCatching {
            remoteFlow(mapper) { 1 }.collect { throw IllegalStateException("downstream") }
        }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
    }
}
