package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

data class PhotosPage(
    val photos: List<Photo>,
    val page: Int,
    val hasNextPage: Boolean,
    val totalCount: Int?
)
