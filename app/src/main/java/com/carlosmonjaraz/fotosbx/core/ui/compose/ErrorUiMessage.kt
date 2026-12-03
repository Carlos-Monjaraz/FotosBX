package com.carlosmonjaraz.fotosbx.core.ui.compose

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.carlosmonjaraz.fotosbx.R
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi

@get:StringRes
val ErrorUi.messageRes: Int
    get() = when (this) {
        ErrorUi.CONNECTION -> R.string.error_connection
        ErrorUi.SERVER -> R.string.error_server
        ErrorUi.NOT_FOUND -> R.string.error_not_found
        ErrorUi.UNKNOWN -> R.string.error_unknown
    }

@Composable
fun errorUiMessages(): Map<ErrorUi, String> =
    ErrorUi.entries.associateWith { error -> stringResource(error.messageRes) }
