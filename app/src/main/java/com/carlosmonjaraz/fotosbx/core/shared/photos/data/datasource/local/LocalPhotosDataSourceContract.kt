package com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo

interface LocalPhotosDataSourceContract {
    suspend fun savePhotos(photos: List<Photo>)

    suspend fun obtainPhoto(photoId: Int): Photo?

    suspend fun markPhotoAsDeleted(photoId: Int)

    suspend fun obtainDeletedPhotoIds(): Set<Int>
}
