package com.carlosmonjaraz.fotosbx.core.arch.exception

sealed class AppException(
    message: String? = null,
    cause: Throwable? = null
) : Exception(message, cause) {

    class Connection(cause: Throwable) : AppException(cause = cause)

    class Http(val code: Int, cause: Throwable) : AppException(message = "HTTP $code", cause = cause)

    class InvalidResponse(message: String, cause: Throwable? = null) : AppException(message, cause)

    class Unknown(cause: Throwable) : AppException(cause = cause)
}
