package com.carlosmonjaraz.fotosbx.core.ui.model

import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException

enum class ErrorUi {
    CONNECTION,
    SERVER,
    NOT_FOUND,
    UNKNOWN
}

fun Throwable.toErrorUi(): ErrorUi = when (this) {
    is AppException.Connection -> ErrorUi.CONNECTION
    is AppException.Http -> if (code == HTTP_NOT_FOUND) ErrorUi.NOT_FOUND else ErrorUi.SERVER
    is AppException.InvalidResponse -> ErrorUi.SERVER
    else -> ErrorUi.UNKNOWN
}

private const val HTTP_NOT_FOUND = 404
