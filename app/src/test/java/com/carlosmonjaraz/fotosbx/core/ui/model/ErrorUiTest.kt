package com.carlosmonjaraz.fotosbx.core.ui.model

import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ErrorUiTest {

    @Test
    fun `given a Connection exception, when toErrorUi, then returns CONNECTION`() {
        assertEquals(ErrorUi.CONNECTION, AppException.Connection(IOException()).toErrorUi())
    }

    @Test
    fun `given an Http 404, when toErrorUi, then returns NOT_FOUND`() {
        assertEquals(ErrorUi.NOT_FOUND, AppException.Http(code = 404, cause = IOException()).toErrorUi())
    }

    @Test
    fun `given any other Http code, when toErrorUi, then returns SERVER`() {
        assertEquals(ErrorUi.SERVER, AppException.Http(code = 500, cause = IOException()).toErrorUi())
        assertEquals(ErrorUi.SERVER, AppException.Http(code = 401, cause = IOException()).toErrorUi())
    }

    @Test
    fun `given an InvalidResponse, when toErrorUi, then returns SERVER`() {
        assertEquals(ErrorUi.SERVER, AppException.InvalidResponse("bad body").toErrorUi())
    }

    @Test
    fun `given an Unknown or foreign throwable, when toErrorUi, then returns UNKNOWN`() {
        assertEquals(ErrorUi.UNKNOWN, AppException.Unknown(RuntimeException()).toErrorUi())
        assertEquals(ErrorUi.UNKNOWN, IllegalStateException().toErrorUi())
    }
}
