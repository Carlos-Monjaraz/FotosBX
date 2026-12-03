package com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.remote

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import kotlinx.coroutines.flow.Flow

interface PhotosDataSourceContract {
    fun obtainPhotos(page: Int, pageSize: Int): Flow<PhotosPage>

    fun obtainPhoto(photoId: Int): Flow<Photo>

    fun deletePhoto(photoId: Int): Flow<Unit>
}
