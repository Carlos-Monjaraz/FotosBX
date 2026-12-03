package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DownloadPhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotoDetailParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DownloadPhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.GetPhotoDetailUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEffect
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoDetailReducerTest {

    private val getPhotoDetailUseCase: GetPhotoDetailUseCase = mockk()
    private val downloadPhotoUseCase: DownloadPhotoUseCase = mockk()

    // backgroundScope is cancelled at the end of each test; runCurrent drives it, advanceUntilIdle ignores its work.
    private fun TestScope.createReducer() =
        PhotoDetailReducer(
            scope = backgroundScope,
            getPhotoDetailUseCase = getPhotoDetailUseCase,
            downloadPhotoUseCase = downloadPhotoUseCase
        )

    private fun givenPhoto(photoId: Int, photo: Photo) {
        every { getPhotoDetailUseCase.execute(PhotoDetailParams(photoId)) } returns flowOf(photo)
    }

    private fun givenFailure(photoId: Int, exception: AppException) {
        every { getPhotoDetailUseCase.execute(PhotoDetailParams(photoId)) } returns flow { throw exception }
    }

    @Test
    fun `given a valid id, when ObtainPhoto, then shows loading and then the photo for the ui`() = runTest {
        givenPhoto(1, PhotoFixtures.firstPhoto)
        val reducer = createReducer()

        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        assertTrue(reducer.state.value.isLoading)
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isLoading)
        assertEquals(1, state.photoId)
        assertEquals("Accusamus beatae ad facilis cum similique qui sunt", state.photo?.title)
        assertEquals(PhotoFixtures.firstPhoto.imageUrl, state.photo?.imageUrl)
        assertNull(state.error)
    }

    @Test
    fun `given the photo does not exist, when ObtainPhoto, then exposes NOT_FOUND`() = runTest {
        givenFailure(99999, AppException.Http(code = 404, cause = IOException()))
        val reducer = createReducer()

        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 99999))
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isLoading)
        assertNull(state.photo)
        assertEquals(ErrorUi.NOT_FOUND, state.error)
    }

    @Test
    fun `given a non positive id, when ObtainPhoto, then exposes NOT_FOUND without calling the use case`() = runTest {
        val reducer = createReducer()

        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 0))
        runCurrent()

        assertEquals(ErrorUi.NOT_FOUND, reducer.state.value.error)
        verify(exactly = 0) { getPhotoDetailUseCase.execute(any()) }
    }

    @Test
    fun `given the photo is loaded, when ObtainPhoto with the same id, then does not request it again`() = runTest {
        givenPhoto(1, PhotoFixtures.firstPhoto)
        val reducer = createReducer()
        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        runCurrent()

        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        runCurrent()

        verify(exactly = 1) { getPhotoDetailUseCase.execute(any()) }
    }

    @Test
    fun `given the request failed, when Retry, then requests the same photo again`() = runTest {
        givenFailure(1, AppException.Connection(IOException("offline")))
        val reducer = createReducer()
        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        runCurrent()
        assertEquals(ErrorUi.CONNECTION, reducer.state.value.error)

        givenPhoto(1, PhotoFixtures.firstPhoto)
        reducer.sendEvent(PhotoDetailEvent.Retry)
        runCurrent()

        val state = reducer.state.value
        assertNull(state.error)
        assertEquals(1, state.photo?.id)
    }

    @Test
    fun `given no photo was requested, when Retry, then does nothing`() = runTest {
        val reducer = createReducer()

        reducer.sendEvent(PhotoDetailEvent.Retry)
        runCurrent()

        verify(exactly = 0) { getPhotoDetailUseCase.execute(any()) }
        assertFalse(reducer.state.value.isLoading)
    }

    @Test
    fun `given the photo is loaded, when OnShareClicked, then emits SharePhoto with its title and url`() = runTest {
        givenPhoto(1, PhotoFixtures.firstPhoto)
        val reducer = createReducer()
        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        runCurrent()

        reducer.effect.test {
            reducer.sendEvent(PhotoDetailEvent.OnShareClicked)

            assertEquals(
                PhotoDetailEffect.SharePhoto(
                    title = "Accusamus beatae ad facilis cum similique qui sunt",
                    imageUrl = PhotoFixtures.firstPhoto.imageUrl
                ),
                awaitItem()
            )
        }
    }

    @Test
    fun `given the photo is not loaded, when OnShareClicked, then emits nothing`() = runTest {
        val reducer = createReducer()

        reducer.effect.test {
            reducer.sendEvent(PhotoDetailEvent.OnShareClicked)
            runCurrent()

            expectNoEvents()
        }
    }

    @Test
    fun `given the photo is loaded, when OnDownloadClicked, then downloads it and emits ShowDownloadStarted`() = runTest {
        givenPhoto(1, PhotoFixtures.firstPhoto)
        every { downloadPhotoUseCase.execute(DownloadPhotoParams(photoId = 1)) } returns flowOf(Unit)
        val reducer = createReducer()
        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        runCurrent()

        reducer.effect.test {
            reducer.sendEvent(PhotoDetailEvent.OnDownloadClicked)

            assertEquals(PhotoDetailEffect.ShowDownloadStarted, awaitItem())
        }
    }

    @Test
    fun `given the download cannot start, when OnDownloadClicked, then emits ShowDownloadError`() = runTest {
        givenPhoto(1, PhotoFixtures.firstPhoto)
        every { downloadPhotoUseCase.execute(any()) } returns flow { throw IllegalArgumentException("invalid url") }
        val reducer = createReducer()
        reducer.sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = 1))
        runCurrent()

        reducer.effect.test {
            reducer.sendEvent(PhotoDetailEvent.OnDownloadClicked)

            assertEquals(PhotoDetailEffect.ShowDownloadError, awaitItem())
        }
    }

    @Test
    fun `given the photo is not loaded, when OnDownloadClicked, then does nothing`() = runTest {
        val reducer = createReducer()

        reducer.sendEvent(PhotoDetailEvent.OnDownloadClicked)
        runCurrent()

        verify(exactly = 0) { downloadPhotoUseCase.execute(any()) }
    }
}
