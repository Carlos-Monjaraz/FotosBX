package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.mapper

import com.carlosmonjaraz.fotosbx.core.arch.Mapper
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi

class PhotoToPhotoUiMapper : Mapper<Photo, PhotoUi>() {

    override fun map(value: Photo): PhotoUi = PhotoUi(
        id = value.id,
        title = value.title.trim().replaceFirstChar(Char::titlecase),
        imageUrl = value.imageUrl,
        thumbnailUrl = value.thumbnailUrl
    )
}
