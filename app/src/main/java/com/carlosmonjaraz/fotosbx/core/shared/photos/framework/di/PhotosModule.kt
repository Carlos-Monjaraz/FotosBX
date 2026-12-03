package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.di

import android.app.DownloadManager
import android.content.Context
import androidx.core.content.getSystemService
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.network.exception.ThrowableToAppExceptionMapper
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.LocalPhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.PhotoDownloaderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.remote.PhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.repository.PhotosRepository
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DeletePhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DownloadPhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.GetPhotoDetailUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.ObtainPhotosUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.local.LocalPhotosDataSource
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.local.PhotoDownloader
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.PhotoEndPoint
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.PhotosDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object PhotosModule {

    @Provides
    @Singleton
    fun providesPhotoEndPoint(retrofit: Retrofit): PhotoEndPoint =
        retrofit.create(PhotoEndPoint::class.java)

    @Provides
    fun providesPhotosDataSourceContract(
        endPoint: PhotoEndPoint,
        exceptionMapper: ThrowableToAppExceptionMapper
    ): PhotosDataSourceContract = PhotosDataSource(
        endPoint = endPoint,
        exceptionMapper = exceptionMapper
    )

    @Provides
    @Singleton
    fun providesLocalPhotosDataSourceContract(): LocalPhotosDataSourceContract =
        LocalPhotosDataSource()

    @Provides
    fun providesPhotoDownloaderContract(@ApplicationContext context: Context): PhotoDownloaderContract =
        PhotoDownloader(downloadManager = checkNotNull(context.getSystemService<DownloadManager>()))

    @Provides
    @Singleton
    fun providesPhotosRepositoryContract(
        dataSource: PhotosDataSourceContract,
        localDataSource: LocalPhotosDataSourceContract,
        photoDownloader: PhotoDownloaderContract
    ): PhotosRepositoryContract = PhotosRepository(
        dataSource = dataSource,
        localDataSource = localDataSource,
        photoDownloader = photoDownloader
    )

    @Provides
    fun providesObtainPhotosUseCase(
        repository: PhotosRepositoryContract,
        dispatcherProvider: CoroutineDispatcherProviderContract
    ): ObtainPhotosUseCase = ObtainPhotosUseCase(
        repository = repository,
        dispatcherProvider = dispatcherProvider
    )

    @Provides
    fun providesGetPhotoDetailUseCase(
        repository: PhotosRepositoryContract,
        dispatcherProvider: CoroutineDispatcherProviderContract
    ): GetPhotoDetailUseCase = GetPhotoDetailUseCase(
        repository = repository,
        dispatcherProvider = dispatcherProvider
    )

    @Provides
    fun providesDeletePhotoUseCase(
        repository: PhotosRepositoryContract,
        dispatcherProvider: CoroutineDispatcherProviderContract
    ): DeletePhotoUseCase = DeletePhotoUseCase(
        repository = repository,
        dispatcherProvider = dispatcherProvider
    )

    @Provides
    fun providesDownloadPhotoUseCase(
        repository: PhotosRepositoryContract,
        dispatcherProvider: CoroutineDispatcherProviderContract
    ): DownloadPhotoUseCase = DownloadPhotoUseCase(
        repository = repository,
        dispatcherProvider = dispatcherProvider
    )
}
