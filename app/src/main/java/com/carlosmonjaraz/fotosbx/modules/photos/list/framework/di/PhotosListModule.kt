package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.di

import com.carlosmonjaraz.fotosbx.core.arch.compose.newReducerScope
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DeletePhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.ObtainPhotosUseCase
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.PhotosReducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@InstallIn(ViewModelComponent::class)
@Module
object PhotosListModule {

    @Provides
    fun providesPhotosReducer(
        dispatcherProvider: CoroutineDispatcherProviderContract,
        obtainPhotosUseCase: ObtainPhotosUseCase,
        deletePhotoUseCase: DeletePhotoUseCase
    ): PhotosReducer = PhotosReducer(
        scope = dispatcherProvider.newReducerScope(),
        obtainPhotosUseCase = obtainPhotosUseCase,
        deletePhotoUseCase = deletePhotoUseCase
    )
}
