package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

data class Photo(
    val id: Int,
    val title: String,
    val imageUrl: String,
    val thumbnailUrl: String
)
