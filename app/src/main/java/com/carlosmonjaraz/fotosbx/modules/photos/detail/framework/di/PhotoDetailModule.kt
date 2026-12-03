package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.di

import com.carlosmonjaraz.fotosbx.core.arch.compose.newReducerScope
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DownloadPhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.GetPhotoDetailUseCase
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.PhotoDetailReducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@InstallIn(ViewModelComponent::class)
@Module
object PhotoDetailModule {

    @Provides
    fun providesPhotoDetailReducer(
        dispatcherProvider: CoroutineDispatcherProviderContract,
        getPhotoDetailUseCase: GetPhotoDetailUseCase,
        downloadPhotoUseCase: DownloadPhotoUseCase
    ): PhotoDetailReducer = PhotoDetailReducer(
        scope = dispatcherProvider.newReducerScope(),
        getPhotoDetailUseCase = getPhotoDetailUseCase,
        downloadPhotoUseCase = downloadPhotoUseCase
    )
}
