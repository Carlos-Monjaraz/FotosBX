package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import kotlinx.coroutines.flow.Flow

interface PhotosRepositoryContract {
    fun obtainPhotos(page: Int, pageSize: Int): Flow<PhotosPage>

    fun obtainPhoto(photoId: Int): Flow<Photo>

    fun deletePhoto(photoId: Int): Flow<Unit>

    fun downloadPhoto(photoId: Int): Flow<Unit>
}
