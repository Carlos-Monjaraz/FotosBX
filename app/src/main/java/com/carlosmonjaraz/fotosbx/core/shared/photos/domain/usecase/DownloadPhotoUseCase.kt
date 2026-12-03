package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import com.carlosmonjaraz.fotosbx.core.arch.UseCase
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DownloadPhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class DownloadPhotoUseCase(
    private val repository: PhotosRepositoryContract,
    private val dispatcherProvider: CoroutineDispatcherProviderContract
) : UseCase<DownloadPhotoParams, Flow<Unit>> {

    override fun execute(params: DownloadPhotoParams): Flow<Unit> =
        repository.downloadPhoto(photoId = params.photoId)
            .flowOn(dispatcherProvider.ioDispatcher())
}
