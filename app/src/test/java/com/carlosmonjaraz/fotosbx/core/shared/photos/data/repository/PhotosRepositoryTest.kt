package com.carlosmonjaraz.fotosbx.core.shared.photos.data.repository

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.LocalPhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.PhotoDownloaderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.remote.PhotosDataSourceContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PhotosRepositoryTest {

    private val dataSource: PhotosDataSourceContract = mockk()
    private val localDataSource: LocalPhotosDataSourceContract = mockk {
        coEvery { savePhotos(any()) } just Runs
        coEvery { markPhotoAsDeleted(any()) } just Runs
        coEvery { obtainDeletedPhotoIds() } returns emptySet()
    }
    private val photoDownloader: PhotoDownloaderContract = mockk {
        coEvery { download(any()) } just Runs
    }
    private val repository = PhotosRepository(dataSource, localDataSource, photoDownloader)

    @Test
    fun `given a remote page, when obtainPhotos, then emits it and caches its photos`() = runTest {
        every { dataSource.obtainPhotos(page = 1, pageSize = 30) } returns flowOf(PhotoFixtures.firstPage)

        repository.obtainPhotos(page = 1, pageSize = 30).test {
            assertEquals(PhotoFixtures.firstPage, awaitItem())
            awaitComplete()
        }
        coVerify(exactly = 1) { localDataSource.savePhotos(PhotoFixtures.firstPage.photos) }
    }

    @Test
    fun `given the remote page fails, when obtainPhotos, then propagates the error and caches nothing`() = runTest {
        every { dataSource.obtainPhotos(any(), any()) } returns flow {
            throw AppException.Connection(IOException("offline"))
        }

        repository.obtainPhotos(page = 1, pageSize = 30).test {
            assertTrue(awaitError() is AppException.Connection)
        }
        coVerify(exactly = 0) { localDataSource.savePhotos(any()) }
    }

    @Test
    fun `given a cached photo, when obtainPhoto, then emits it without calling the remote source`() = runTest {
        coEvery { localDataSource.obtainPhoto(1) } returns PhotoFixtures.firstPhoto

        repository.obtainPhoto(photoId = 1).test {
            assertEquals(PhotoFixtures.firstPhoto, awaitItem())
            awaitComplete()
        }
        verify(exactly = 0) { dataSource.obtainPhoto(any()) }
    }

    @Test
    fun `given a photo that is not cached, when obtainPhoto, then fetches it remotely and caches it`() = runTest {
        coEvery { localDataSource.obtainPhoto(2) } returns null
        every { dataSource.obtainPhoto(2) } returns flowOf(PhotoFixtures.secondPhoto)

        repository.obtainPhoto(photoId = 2).test {
            assertEquals(PhotoFixtures.secondPhoto, awaitItem())
            awaitComplete()
        }
        coVerify(exactly = 1) { localDataSource.savePhotos(listOf(PhotoFixtures.secondPhoto)) }
    }

    @Test
    fun `given a photo that is not cached and the remote fails, when obtainPhoto, then propagates the error`() = runTest {
        coEvery { localDataSource.obtainPhoto(any()) } returns null
        every { dataSource.obtainPhoto(any()) } returns flow {
            throw AppException.Connection(IOException("offline"))
        }

        repository.obtainPhoto(photoId = 3).test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }

    @Test
    fun `given a deleted photo, when obtainPhotos, then hides it, discounts it from the total and does not cache it`() = runTest {
        coEvery { localDataSource.obtainDeletedPhotoIds() } returns setOf(1)
        every { dataSource.obtainPhotos(any(), any()) } returns flowOf(PhotoFixtures.firstPage)

        repository.obtainPhotos(page = 1, pageSize = 30).test {
            val page = awaitItem()
            assertEquals(listOf(PhotoFixtures.secondPhoto), page.photos)
            assertEquals(4999, page.totalCount)
            awaitComplete()
        }
        coVerify(exactly = 1) { localDataSource.savePhotos(listOf(PhotoFixtures.secondPhoto)) }
    }

    @Test
    fun `given the remote accepts it, when deletePhoto, then marks the photo as deleted locally`() = runTest {
        every { dataSource.deletePhoto(1) } returns flowOf(Unit)

        repository.deletePhoto(photoId = 1).test {
            awaitItem()
            awaitComplete()
        }
        coVerify(exactly = 1) { localDataSource.markPhotoAsDeleted(1) }
    }

    @Test
    fun `given the remote delete fails, when deletePhoto, then propagates the error and keeps the photo`() = runTest {
        every { dataSource.deletePhoto(any()) } returns flow {
            throw AppException.Connection(IOException("offline"))
        }

        repository.deletePhoto(photoId = 1).test {
            assertTrue(awaitError() is AppException.Connection)
        }
        coVerify(exactly = 0) { localDataSource.markPhotoAsDeleted(any()) }
    }

    @Test
    fun `given a cached photo, when downloadPhoto, then downloads that photo`() = runTest {
        coEvery { localDataSource.obtainPhoto(1) } returns PhotoFixtures.firstPhoto

        repository.downloadPhoto(photoId = 1).test {
            awaitItem()
            awaitComplete()
        }
        coVerify(exactly = 1) { photoDownloader.download(PhotoFixtures.firstPhoto) }
    }

    @Test
    fun `given the download cannot start, when downloadPhoto, then propagates the error`() = runTest {
        coEvery { localDataSource.obtainPhoto(1) } returns PhotoFixtures.firstPhoto
        coEvery { photoDownloader.download(any()) } throws IllegalArgumentException("invalid url")

        repository.downloadPhoto(photoId = 1).test {
            assertTrue(awaitError() is IllegalArgumentException)
        }
    }
}
