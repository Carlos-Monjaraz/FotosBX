package com.carlosmonjaraz.fotosbx.core.network.exception

import com.carlosmonjaraz.fotosbx.core.arch.Mapper
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import retrofit2.HttpException
import java.io.IOException

class ThrowableToAppExceptionMapper : Mapper<Throwable, AppException>() {

    override fun map(value: Throwable): AppException = when (value) {
        is AppException -> value
        is HttpException -> AppException.Http(code = value.code(), cause = value)
        is JsonParseException, is MalformedJsonException ->
            AppException.InvalidResponse(message = INVALID_BODY_MESSAGE, cause = value)
        is IOException -> AppException.Connection(cause = value)
        else -> AppException.Unknown(cause = value)
    }

    private companion object {
        const val INVALID_BODY_MESSAGE = "Respuesta inválida"
    }
}
