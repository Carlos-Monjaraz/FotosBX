package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DeletePhotoParams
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

class DeletePhotoUseCaseTest {

    private val repository: PhotosRepositoryContract = mockk()
    private val dispatcherProvider: CoroutineDispatcherProviderContract = mockk {
        every { ioDispatcher() } returns Dispatchers.Unconfined
    }
    private val useCase = DeletePhotoUseCase(repository, dispatcherProvider)

    @Test
    fun `given a photo id, when execute, then deletes that photo through the repository`() = runTest {
        every { repository.deletePhoto(photoId = 7) } returns flowOf(Unit)

        useCase.execute(DeletePhotoParams(photoId = 7)).test {
            awaitItem()
            awaitComplete()
        }
        verify(exactly = 1) { repository.deletePhoto(photoId = 7) }
    }

    @Test
    fun `given the repository fails, when execute, then propagates the AppException`() = runTest {
        every { repository.deletePhoto(any()) } returns flow {
            throw AppException.Connection(IOException("offline"))
        }

        useCase.execute(DeletePhotoParams(photoId = 7)).test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }
}
