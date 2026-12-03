package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

data class DeletePhotoParams(val photoId: Int) {
    init {
        require(photoId > 0) { "photoId must be positive, was $photoId" }
    }
}
