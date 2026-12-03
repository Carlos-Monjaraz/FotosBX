package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class PhotoUi(
    val id: Int,
    val title: String,
    val imageUrl: String,
    val thumbnailUrl: String
)
