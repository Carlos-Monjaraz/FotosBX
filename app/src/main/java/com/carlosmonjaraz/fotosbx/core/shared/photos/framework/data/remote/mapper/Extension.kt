package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.mapper

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.PhotoEndPoint
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.model.PhotoResponse
import retrofit2.Response

private val photoMapper = PhotoResponseToPhotoMapper()

fun PhotoResponse.toPhoto(): Photo? = photoMapper.map(this)

fun List<PhotoResponse>.toPhotos(): List<Photo> = mapNotNull(photoMapper::map)

fun Response<List<PhotoResponse>>.toPhotosPage(page: Int, pageSize: Int): PhotosPage {
    val remotePhotos = body().orEmpty()
    val totalCount = headers()[PhotoEndPoint.TOTAL_COUNT_HEADER]?.toIntOrNull()
    val loadedCount = (page - 1) * pageSize + remotePhotos.size
    val hasNextPage = remotePhotos.isNotEmpty() &&
        (totalCount?.let { loadedCount < it } ?: (remotePhotos.size == pageSize))

    return PhotosPage(
        photos = remotePhotos.toPhotos(),
        page = page,
        hasNextPage = hasNextPage,
        totalCount = totalCount
    )
}
