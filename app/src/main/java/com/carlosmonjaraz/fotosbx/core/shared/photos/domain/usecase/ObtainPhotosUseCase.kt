package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import com.carlosmonjaraz.fotosbx.core.arch.UseCase
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPageParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class ObtainPhotosUseCase(
    private val repository: PhotosRepositoryContract,
    private val dispatcherProvider: CoroutineDispatcherProviderContract
) : UseCase<PhotosPageParams, Flow<PhotosPage>> {

    override fun execute(params: PhotosPageParams): Flow<PhotosPage> =
        repository.obtainPhotos(
            page = params.page,
            pageSize = params.pageSize
        ).flowOn(dispatcherProvider.ioDispatcher())
}
