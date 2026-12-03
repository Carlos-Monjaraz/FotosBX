package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.local

import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.LocalPhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import java.util.concurrent.ConcurrentHashMap

class LocalPhotosDataSource : LocalPhotosDataSourceContract {

    private val photosById = ConcurrentHashMap<Int, Photo>()
    private val deletedPhotoIds: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    override suspend fun savePhotos(photos: List<Photo>) {
        photos.forEach { photo -> photosById[photo.id] = photo }
    }

    override suspend fun obtainPhoto(photoId: Int): Photo? = photosById[photoId]

    override suspend fun markPhotoAsDeleted(photoId: Int) {
        photosById.remove(photoId)
        deletedPhotoIds.add(photoId)
    }

    override suspend fun obtainDeletedPhotoIds(): Set<Int> = deletedPhotoIds.toSet()
}
