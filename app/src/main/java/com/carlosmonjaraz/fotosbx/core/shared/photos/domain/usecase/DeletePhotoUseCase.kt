package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import com.carlosmonjaraz.fotosbx.core.arch.UseCase
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DeletePhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class DeletePhotoUseCase(
    private val repository: PhotosRepositoryContract,
    private val dispatcherProvider: CoroutineDispatcherProviderContract
) : UseCase<DeletePhotoParams, Flow<Unit>> {

    override fun execute(params: DeletePhotoParams): Flow<Unit> =
        repository.deletePhoto(photoId = params.photoId)
            .flowOn(dispatcherProvider.ioDispatcher())
}
