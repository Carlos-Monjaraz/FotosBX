package com.carlosmonjaraz.fotosbx.core.navigation.model

import kotlinx.serialization.Serializable

@Serializable
data object PhotosRoute

@Serializable
data class PhotoDetailRoute(val photoId: Int)
