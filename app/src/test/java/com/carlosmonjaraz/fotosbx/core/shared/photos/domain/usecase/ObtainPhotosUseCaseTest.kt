package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPageParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class ObtainPhotosUseCaseTest {

    private val repository: PhotosRepositoryContract = mockk()
    private val dispatcherProvider: CoroutineDispatcherProviderContract = mockk {
        every { ioDispatcher() } returns Dispatchers.Unconfined
    }
    private val useCase = ObtainPhotosUseCase(repository, dispatcherProvider)

    @Test
    fun `given page params, when execute, then emits the repository page for those params`() = runTest {
        every { repository.obtainPhotos(page = 3, pageSize = 20) } returns flowOf(PhotoFixtures.firstPage)

        useCase.execute(PhotosPageParams(page = 3, pageSize = 20)).test {
            assertEquals(PhotoFixtures.firstPage, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `given the repository fails, when execute, then propagates the AppException`() = runTest {
        every { repository.obtainPhotos(any(), any()) } returns flow {
            throw AppException.Connection(IOException("offline"))
        }

        useCase.execute(PhotosPageParams()).test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }

    @Test
    fun `when execute, then the repository flow runs on the io dispatcher`() = runTest {
        val ioDispatcher = StandardTestDispatcher(testScheduler)
        every { dispatcherProvider.ioDispatcher() } returns ioDispatcher
        var collectedOn: CoroutineContext.Element? = null
        every { repository.obtainPhotos(any(), any()) } returns flow {
            collectedOn = currentCoroutineContext()[ContinuationInterceptor]
            emit(PhotoFixtures.firstPage)
        }

        useCase.execute(PhotosPageParams()).first()

        assertSame(ioDispatcher, collectedOn)
    }
}
