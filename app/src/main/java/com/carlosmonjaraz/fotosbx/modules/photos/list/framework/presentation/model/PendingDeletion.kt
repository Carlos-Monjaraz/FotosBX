package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi

@Immutable
data class PendingDeletion(
    val photo: PhotoUi,
    val index: Int,
    val isCommitting: Boolean
)
