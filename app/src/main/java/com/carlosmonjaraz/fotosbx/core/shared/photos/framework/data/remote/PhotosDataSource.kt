package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote

import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.network.exception.ThrowableToAppExceptionMapper
import com.carlosmonjaraz.fotosbx.core.network.remoteFlow
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.remote.PhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.mapper.toPhoto
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.mapper.toPhotosPage
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

class PhotosDataSource(
    private val endPoint: PhotoEndPoint,
    private val exceptionMapper: ThrowableToAppExceptionMapper
) : PhotosDataSourceContract {

    override fun obtainPhotos(page: Int, pageSize: Int): Flow<PhotosPage> =
        remoteFlow(exceptionMapper) {
            val response = endPoint.obtainPhotos(page = page, limit = pageSize)
            if (!response.isSuccessful) throw HttpException(response)
            response.toPhotosPage(page = page, pageSize = pageSize)
        }

    override fun obtainPhoto(photoId: Int): Flow<Photo> =
        remoteFlow(exceptionMapper) {
            endPoint.obtainPhoto(photoId = photoId).toPhoto()
                ?: throw AppException.InvalidResponse(message = "Photo $photoId came without a valid id")
        }

    override fun deletePhoto(photoId: Int): Flow<Unit> =
        remoteFlow(exceptionMapper) {
            val response = endPoint.deletePhoto(photoId = photoId)
            if (!response.isSuccessful) throw HttpException(response)
        }
}
