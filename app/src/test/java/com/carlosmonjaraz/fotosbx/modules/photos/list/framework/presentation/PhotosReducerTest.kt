package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DeletePhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPageParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DeletePhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.ObtainPhotosUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEffect
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class PhotosReducerTest {

    private val obtainPhotosUseCase: ObtainPhotosUseCase = mockk()
    private val deletePhotoUseCase: DeletePhotoUseCase = mockk()

    // backgroundScope is cancelled at the end of each test; runCurrent drives it, advanceUntilIdle ignores its work.
    private fun TestScope.createReducer() = PhotosReducer(
        scope = backgroundScope,
        obtainPhotosUseCase = obtainPhotosUseCase,
        deletePhotoUseCase = deletePhotoUseCase
    )

    private fun givenPage(page: Int, result: Flow<PhotosPage>) {
        every { obtainPhotosUseCase.execute(PhotosPageParams(page = page)) } returns result
    }

    private fun givenDeletion(photoId: Int, result: Flow<Unit>) {
        every { deletePhotoUseCase.execute(DeletePhotoParams(photoId = photoId)) } returns result
    }

    private fun pageOf(page: Int, vararg photos: Photo, hasNextPage: Boolean = true) = PhotosPage(
        photos = photos.toList(),
        page = page,
        hasNextPage = hasNextPage,
        totalCount = 5000
    )

    private fun failing(exception: AppException): Flow<PhotosPage> = flow { throw exception }

    private fun TestScope.loadedReducer(): PhotosReducer {
        givenPage(1, flowOf(PhotoFixtures.firstPage))
        return createReducer().also {
            it.sendEvent(PhotosEvent.ObtainPhotos)
            runCurrent()
        }
    }

    @Test
    fun `given the initial state, when ObtainPhotos, then shows loading and then the first page`() = runTest {
        givenPage(1, flowOf(PhotoFixtures.firstPage))
        val reducer = createReducer()

        reducer.sendEvent(PhotosEvent.ObtainPhotos)
        assertTrue(reducer.state.value.isLoading)
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isLoading)
        assertEquals(listOf(1, 2), state.photos.map { it.id })
        assertEquals(5000, state.totalCount)
        assertEquals(1, state.lastLoadedPage)
        assertTrue(state.hasNextPage)
        assertNull(state.error)
    }

    @Test
    fun `given the first page fails, when ObtainPhotos, then exposes the error and stops loading`() = runTest {
        givenPage(1, failing(AppException.Connection(IOException("offline"))))
        val reducer = createReducer()

        reducer.sendEvent(PhotosEvent.ObtainPhotos)
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isLoading)
        assertEquals(ErrorUi.CONNECTION, state.error)
        assertTrue(state.photos.isEmpty())
    }

    @Test
    fun `given photos already loaded, when ObtainPhotos again, then does not request them again`() = runTest {
        val reducer = loadedReducer()

        reducer.sendEvent(PhotosEvent.ObtainPhotos)
        runCurrent()

        verify(exactly = 1) { obtainPhotosUseCase.execute(any()) }
    }

    @Test
    fun `given the first page failed, when Retry, then loads the first page`() = runTest {
        givenPage(1, failing(AppException.Connection(IOException("offline"))))
        val reducer = createReducer()
        reducer.sendEvent(PhotosEvent.ObtainPhotos)
        runCurrent()

        givenPage(1, flowOf(PhotoFixtures.firstPage))
        reducer.sendEvent(PhotosEvent.Retry)
        runCurrent()

        val state = reducer.state.value
        assertNull(state.error)
        assertEquals(2, state.photos.size)
    }

    @Test
    fun `given a loaded first page, when LoadNextPage, then appends page 2 without duplicated ids`() = runTest {
        val reducer = loadedReducer()
        givenPage(2, flowOf(pageOf(2, PhotoFixtures.secondPhoto, PhotoFixtures.thirdPhoto)))

        reducer.sendEvent(PhotosEvent.LoadNextPage)
        assertTrue(reducer.state.value.isLoadingNextPage)
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isLoadingNextPage)
        assertEquals(listOf(1, 2, 3), state.photos.map { it.id })
        assertEquals(2, state.lastLoadedPage)
    }

    @Test
    fun `given the last page is loaded, when LoadNextPage, then does not request more`() = runTest {
        givenPage(1, flowOf(pageOf(1, PhotoFixtures.firstPhoto, hasNextPage = false)))
        val reducer = createReducer()
        reducer.sendEvent(PhotosEvent.ObtainPhotos)
        runCurrent()

        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()

        verify(exactly = 0) { obtainPhotosUseCase.execute(PhotosPageParams(page = 2)) }
    }

    @Test
    fun `given a next page in flight, when LoadNextPage again, then requests it only once`() = runTest {
        val reducer = loadedReducer()
        val pendingPage = CompletableDeferred<PhotosPage>()
        givenPage(2, flow { emit(pendingPage.await()) })

        reducer.sendEvent(PhotosEvent.LoadNextPage)
        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()

        verify(exactly = 1) { obtainPhotosUseCase.execute(PhotosPageParams(page = 2)) }
    }

    @Test
    fun `given the next page fails, when LoadNextPage, then keeps the photos and waits for RetryNextPage`() = runTest {
        val reducer = loadedReducer()
        givenPage(2, failing(AppException.Http(code = 500, cause = IOException())))

        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()
        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()

        val state = reducer.state.value
        assertEquals(ErrorUi.SERVER, state.nextPageError)
        assertEquals(2, state.photos.size)
        assertFalse(state.isLoadingNextPage)
        verify(exactly = 1) { obtainPhotosUseCase.execute(PhotosPageParams(page = 2)) }
    }

    @Test
    fun `given the next page failed, when RetryNextPage, then requests the same page again`() = runTest {
        val reducer = loadedReducer()
        givenPage(2, failing(AppException.Connection(IOException("offline"))))
        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()

        givenPage(2, flowOf(pageOf(2, PhotoFixtures.thirdPhoto)))
        reducer.sendEvent(PhotosEvent.RetryNextPage)
        runCurrent()

        val state = reducer.state.value
        assertNull(state.nextPageError)
        assertEquals(listOf(1, 2, 3), state.photos.map { it.id })
    }

    @Test
    fun `given loaded photos, when Refresh succeeds, then replaces them with the fresh first page`() = runTest {
        val reducer = loadedReducer()
        givenPage(1, flowOf(pageOf(1, PhotoFixtures.thirdPhoto)))

        reducer.sendEvent(PhotosEvent.Refresh)
        assertTrue(reducer.state.value.isRefreshing)
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isRefreshing)
        assertEquals(listOf(3), state.photos.map { it.id })
    }

    @Test
    fun `given loaded photos, when Refresh fails, then keeps the photos and emits ShowError`() = runTest {
        val reducer = loadedReducer()
        givenPage(1, failing(AppException.Connection(IOException("offline"))))

        reducer.effect.test {
            reducer.sendEvent(PhotosEvent.Refresh)

            assertEquals(PhotosEffect.ShowError(ErrorUi.CONNECTION), awaitItem())
        }
        val state = reducer.state.value
        assertFalse(state.isRefreshing)
        assertEquals(2, state.photos.size)
        assertNull(state.error)
    }

    @Test
    fun `given a next page in flight, when Refresh, then the stale page is never appended`() = runTest {
        val reducer = loadedReducer()
        val pendingPage = CompletableDeferred<PhotosPage>()
        givenPage(2, flow { emit(pendingPage.await()) })
        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()

        givenPage(1, flowOf(pageOf(1, PhotoFixtures.firstPhoto)))
        reducer.sendEvent(PhotosEvent.Refresh)
        pendingPage.complete(pageOf(2, PhotoFixtures.thirdPhoto))
        runCurrent()

        val state = reducer.state.value
        assertFalse(state.isLoadingNextPage)
        assertEquals(listOf(1), state.photos.map { it.id })
        assertEquals(1, state.lastLoadedPage)
    }

    @Test
    fun `when OnPhotoClicked, then emits NavigateToPhotoDetail with that id`() = runTest {
        val reducer = createReducer()

        reducer.effect.test {
            reducer.sendEvent(PhotosEvent.OnPhotoClicked(photoId = 42))

            assertEquals(PhotosEffect.NavigateToPhotoDetail(photoId = 42), awaitItem())
        }
    }

    @Test
    fun `given the first page is loading, when Retry, then does not request it twice`() = runTest {
        val pendingPage = CompletableDeferred<PhotosPage>()
        givenPage(1, flow { emit(pendingPage.await()) })
        val reducer = createReducer()

        reducer.sendEvent(PhotosEvent.ObtainPhotos)
        reducer.sendEvent(PhotosEvent.Retry)
        runCurrent()

        verify(exactly = 1) { obtainPhotosUseCase.execute(any()) }
    }

    @Test
    fun `given a failed next page, when Refresh succeeds, then clears the error and restarts at page 1`() = runTest {
        val reducer = loadedReducer()
        givenPage(2, failing(AppException.Connection(IOException("offline"))))
        reducer.sendEvent(PhotosEvent.LoadNextPage)
        runCurrent()

        reducer.sendEvent(PhotosEvent.Refresh)
        runCurrent()

        val state = reducer.state.value
        assertNull(state.nextPageError)
        assertTrue(state.hasNextPage)
        assertEquals(1, state.lastLoadedPage)
    }

    @Test
    fun `given a loaded photo, when OnDeletePhoto, then hides it at once and offers undo without calling the server`() =
        runTest {
            val reducer = loadedReducer()

            reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))
            runCurrent()

            val state = reducer.state.value
            assertEquals(listOf(2), state.photos.map { it.id })
            assertEquals(4999, state.totalCount)
            assertEquals(1, state.undoablePhotoId)
            verify(exactly = 0) { deletePhotoUseCase.execute(any()) }
        }

    @Test
    fun `given a photo that is not listed, when OnDeletePhoto, then nothing changes`() = runTest {
        val reducer = loadedReducer()
        val before = reducer.state.value

        reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 99))
        runCurrent()

        assertEquals(before, reducer.state.value)
    }

    @Test
    fun `given a pending deletion, when UndoDeletePhoto, then puts the photo back in its place and never deletes it`() =
        runTest {
            val reducer = loadedReducer()
            reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))
            runCurrent()

            reducer.sendEvent(PhotosEvent.UndoDeletePhoto(photoId = 1))
            advanceTimeBy(PhotosReducer.UNDO_WINDOW * 2)
            runCurrent()

            val state = reducer.state.value
            assertEquals(listOf(1, 2), state.photos.map { it.id })
            assertEquals(5000, state.totalCount)
            assertNull(state.undoablePhotoId)
            assertTrue(state.pendingDeletions.isEmpty())
            verify(exactly = 0) { deletePhotoUseCase.execute(any()) }
        }

    @Test
    fun `given a pending deletion, when the undo window closes, then deletes it remotely, still hidden`() = runTest {
        val reducer = loadedReducer()
        givenDeletion(1, flowOf(Unit))
        reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))

        advanceTimeBy(PhotosReducer.UNDO_WINDOW - 1.milliseconds)
        runCurrent()
        verify(exactly = 0) { deletePhotoUseCase.execute(any()) }

        advanceTimeBy(1.milliseconds)
        runCurrent()

        val state = reducer.state.value
        assertEquals(listOf(2), state.photos.map { it.id })
        assertEquals(4999, state.totalCount)
        assertNull(state.undoablePhotoId)
        assertTrue(state.pendingDeletions.isEmpty())
        verify(exactly = 1) { deletePhotoUseCase.execute(DeletePhotoParams(photoId = 1)) }
    }

    @Test
    fun `given a pending deletion, when another photo is deleted, then the first one is sent right away`() = runTest {
        val reducer = loadedReducer()
        givenDeletion(1, flowOf(Unit))
        givenDeletion(2, flowOf(Unit))
        reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))
        runCurrent()

        reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 2))
        runCurrent()

        assertEquals(2, reducer.state.value.undoablePhotoId)
        verify(exactly = 1) { deletePhotoUseCase.execute(DeletePhotoParams(photoId = 1)) }
        verify(exactly = 0) { deletePhotoUseCase.execute(DeletePhotoParams(photoId = 2)) }

        advanceTimeBy(PhotosReducer.UNDO_WINDOW)
        runCurrent()

        verify(exactly = 1) { deletePhotoUseCase.execute(DeletePhotoParams(photoId = 1)) }
        verify(exactly = 1) { deletePhotoUseCase.execute(DeletePhotoParams(photoId = 2)) }
        assertTrue(reducer.state.value.photos.isEmpty())
    }

    @Test
    fun `given the remote delete fails, when the undo window closes, then restores it and emits ShowDeleteError`() =
        runTest {
            val reducer = loadedReducer()
            givenDeletion(1, flow { throw AppException.Connection(IOException("offline")) })

            reducer.effect.test {
                reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))
                advanceTimeBy(PhotosReducer.UNDO_WINDOW)
                runCurrent()

                assertEquals(PhotosEffect.ShowDeleteError, awaitItem())
            }
            val state = reducer.state.value
            assertEquals(listOf(1, 2), state.photos.map { it.id })
            assertEquals(5000, state.totalCount)
            assertTrue(state.pendingDeletions.isEmpty())
        }

    @Test
    fun `given a deletion already sent, when UndoDeletePhoto arrives, then it is ignored`() = runTest {
        val reducer = loadedReducer()
        val pendingDelete = CompletableDeferred<Unit>()
        givenDeletion(1, flow { emit(pendingDelete.await()) })
        reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))
        advanceTimeBy(PhotosReducer.UNDO_WINDOW)
        runCurrent()

        reducer.sendEvent(PhotosEvent.UndoDeletePhoto(photoId = 1))
        runCurrent()

        assertEquals(listOf(2), reducer.state.value.photos.map { it.id })
        verify(exactly = 1) { deletePhotoUseCase.execute(any()) }
    }

    @Test
    fun `given a pending deletion, when Refresh brings the photo back, then it stays hidden`() = runTest {
        val reducer = loadedReducer()
        reducer.sendEvent(PhotosEvent.OnDeletePhoto(photoId = 1))
        runCurrent()

        reducer.sendEvent(PhotosEvent.Refresh)
        runCurrent()

        val state = reducer.state.value
        assertEquals(listOf(2), state.photos.map { it.id })
        assertEquals(4999, state.totalCount)
    }

    @Test
    fun `given pages whose photos were all deleted, when Refresh, then continues until it finds photos`() = runTest {
        val reducer = loadedReducer()
        givenPage(1, flowOf(pageOf(1)))
        givenPage(2, flowOf(pageOf(2)))
        givenPage(3, flowOf(pageOf(3, PhotoFixtures.thirdPhoto)))

        reducer.sendEvent(PhotosEvent.Refresh)
        runCurrent()

        val state = reducer.state.value
        assertEquals(listOf(3), state.photos.map { it.id })
        assertEquals(3, state.lastLoadedPage)
        assertFalse(state.isLoadingNextPage)
    }

    @Test
    fun `given a first page without photos and the next one fails, when Refresh, then stops and shows the error`() =
        runTest {
            val reducer = loadedReducer()
            givenPage(1, flowOf(pageOf(1)))
            givenPage(2, failing(AppException.Connection(IOException("offline"))))

            reducer.sendEvent(PhotosEvent.Refresh)
            runCurrent()

            val state = reducer.state.value
            assertTrue(state.photos.isEmpty())
            assertEquals(ErrorUi.CONNECTION, state.nextPageError)
            verify(exactly = 1) { obtainPhotosUseCase.execute(PhotosPageParams(page = 2)) }
        }
}
