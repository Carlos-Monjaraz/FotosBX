package com.carlosmonjaraz.fotosbx.core.network.exception

import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.google.gson.JsonSyntaxException
import com.google.gson.stream.MalformedJsonException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ThrowableToAppExceptionMapperTest {

    private val mapper = ThrowableToAppExceptionMapper()

    @Test
    fun `given an HttpException, when map, then returns Http with its status code`() {
        val httpException = HttpException(Response.error<Any>(404, "".toResponseBody()))

        val result = mapper.map(httpException)

        assertTrue(result is AppException.Http)
        assertEquals(404, (result as AppException.Http).code)
        assertSame(httpException, result.cause)
    }

    @Test
    fun `given an IOException, when map, then returns Connection`() {
        val ioException = IOException("timeout")

        val result = mapper.map(ioException)

        assertTrue(result is AppException.Connection)
        assertSame(ioException, result.cause)
    }

    @Test
    fun `given a body with the wrong shape, when map, then returns InvalidResponse`() {
        val result = mapper.map(JsonSyntaxException("Expected BEGIN_ARRAY"))

        assertTrue(result is AppException.InvalidResponse)
    }

    @Test
    fun `given a malformed json, when map, then returns InvalidResponse instead of Connection`() {
        val result = mapper.map(MalformedJsonException("Unterminated object"))

        assertTrue(result is AppException.InvalidResponse)
    }

    @Test
    fun `given an AppException, when map, then returns the same instance`() {
        val appException = AppException.InvalidResponse(message = "already mapped")

        assertSame(appException, mapper.map(appException))
    }

    @Test
    fun `given an unexpected exception, when map, then returns Unknown keeping the cause`() {
        val unexpected = IllegalStateException("boom")

        val result = mapper.map(unexpected)

        assertTrue(result is AppException.Unknown)
        assertSame(unexpected, result.cause)
    }
}
