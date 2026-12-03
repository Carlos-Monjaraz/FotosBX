package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.mapper

import com.carlosmonjaraz.fotosbx.core.arch.Mapper
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.model.PhotoResponse

class PhotoResponseToPhotoMapper : Mapper<PhotoResponse, Photo?>() {

    override fun map(value: PhotoResponse): Photo? {
        val id = value.id?.takeIf { it > 0 } ?: return null
        return Photo(
            id = id,
            title = value.title.orEmpty(),
            imageUrl = value.url.orEmpty(),
            thumbnailUrl = value.thumbnailUrl.orEmpty()
        )
    }
}
