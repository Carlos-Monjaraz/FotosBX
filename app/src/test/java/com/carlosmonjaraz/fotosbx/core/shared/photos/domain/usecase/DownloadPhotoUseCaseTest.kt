package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DownloadPhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DownloadPhotoUseCaseTest {

    private val repository: PhotosRepositoryContract = mockk()
    private val dispatcherProvider: CoroutineDispatcherProviderContract = mockk {
        every { ioDispatcher() } returns Dispatchers.Unconfined
    }
    private val useCase = DownloadPhotoUseCase(repository, dispatcherProvider)

    @Test
    fun `given a photo id, when execute, then downloads that photo through the repository`() = runTest {
        every { repository.downloadPhoto(photoId = 7) } returns flowOf(Unit)

        useCase.execute(DownloadPhotoParams(photoId = 7)).test {
            awaitItem()
            awaitComplete()
        }
        verify(exactly = 1) { repository.downloadPhoto(photoId = 7) }
    }

    @Test
    fun `given the repository fails, when execute, then propagates the AppException`() = runTest {
        every { repository.downloadPhoto(any()) } returns flow {
            throw AppException.Connection(IOException("offline"))
        }

        useCase.execute(DownloadPhotoParams(photoId = 7)).test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }
}
