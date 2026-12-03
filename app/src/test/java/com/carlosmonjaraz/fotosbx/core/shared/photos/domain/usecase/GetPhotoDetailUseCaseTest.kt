package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.coroutine.CoroutineDispatcherProviderContract
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotoDetailParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.repository.PhotosRepositoryContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class GetPhotoDetailUseCaseTest {

    private val repository: PhotosRepositoryContract = mockk()
    private val dispatcherProvider: CoroutineDispatcherProviderContract = mockk {
        every { ioDispatcher() } returns Dispatchers.Unconfined
    }
    private val useCase = GetPhotoDetailUseCase(repository, dispatcherProvider)

    @Test
    fun `given a photo id, when execute, then emits that photo from the repository`() = runTest {
        every { repository.obtainPhoto(photoId = 1) } returns flowOf(PhotoFixtures.firstPhoto)

        useCase.execute(PhotoDetailParams(photoId = 1)).test {
            assertEquals(PhotoFixtures.firstPhoto, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `given the repository fails, when execute, then propagates the AppException`() = runTest {
        every { repository.obtainPhoto(any()) } returns flow {
            throw AppException.Http(code = 404, cause = HttpException(Response.error<Any>(404, "".toResponseBody())))
        }

        useCase.execute(PhotoDetailParams(photoId = 99)).test {
            val error = awaitError()
            assertTrue(error is AppException.Http)
            assertEquals(404, (error as AppException.Http).code)
        }
    }
}
