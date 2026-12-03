package com.carlosmonjaraz.fotosbx.core.shared.photos.data.repository

import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.LocalPhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.PhotoDownloaderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.remote.PhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

class PhotosRepository(
    private val dataSource: PhotosDataSourceContract,
    private val localDataSource: LocalPhotosDataSourceContract,
    private val photoDownloader: PhotoDownloaderContract
) : PhotosRepositoryContract {

    override fun obtainPhotos(page: Int, pageSize: Int): Flow<PhotosPage> =
        dataSource.obtainPhotos(page = page, pageSize = pageSize)
            .map { photosPage -> photosPage.withoutDeleted(localDataSource.obtainDeletedPhotoIds()) }
            .onEach { photosPage -> localDataSource.savePhotos(photosPage.photos) }

    override fun obtainPhoto(photoId: Int): Flow<Photo> = flow {
        val cachedPhoto = localDataSource.obtainPhoto(photoId)
        if (cachedPhoto != null) {
            emit(cachedPhoto)
        } else {
            emitAll(
                dataSource.obtainPhoto(photoId)
                    .onEach { remotePhoto -> localDataSource.savePhotos(listOf(remotePhoto)) }
            )
        }
    }

    override fun deletePhoto(photoId: Int): Flow<Unit> =
        dataSource.deletePhoto(photoId = photoId)
            .onEach { localDataSource.markPhotoAsDeleted(photoId) }

    override fun downloadPhoto(photoId: Int): Flow<Unit> =
        obtainPhoto(photoId).map { photo -> photoDownloader.download(photo) }
}

private fun PhotosPage.withoutDeleted(deletedPhotoIds: Set<Int>): PhotosPage {
    if (deletedPhotoIds.isEmpty()) return this
    return copy(
        photos = photos.filterNot { photo -> photo.id in deletedPhotoIds },
        totalCount = totalCount?.minus(deletedPhotoIds.size)?.coerceAtLeast(0)
    )
}
