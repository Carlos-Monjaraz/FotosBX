package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import com.carlosmonjaraz.fotosbx.core.arch.UseCase
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotoDetailParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class GetPhotoDetailUseCase(
    private val repository: PhotosRepositoryContract,
    private val dispatcherProvider: CoroutineDispatcherProviderContract
) : UseCase<PhotoDetailParams, Flow<Photo>> {

    override fun execute(params: PhotoDetailParams): Flow<Photo> =
        repository.obtainPhoto(photoId = params.photoId)
            .flowOn(dispatcherProvider.ioDispatcher())
}
