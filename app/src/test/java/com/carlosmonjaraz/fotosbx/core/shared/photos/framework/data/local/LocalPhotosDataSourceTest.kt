package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.local

import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPhotosDataSourceTest {

    private val localDataSource = LocalPhotosDataSource()

    @Test
    fun `given nothing saved, when obtainPhoto, then returns null`() = runTest {
        assertNull(localDataSource.obtainPhoto(1))
    }

    @Test
    fun `given saved photos, when obtainPhoto, then returns the one with that id`() = runTest {
        localDataSource.savePhotos(listOf(PhotoFixtures.firstPhoto, PhotoFixtures.secondPhoto))

        assertEquals(PhotoFixtures.secondPhoto, localDataSource.obtainPhoto(2))
    }

    @Test
    fun `given a photo saved twice, when obtainPhoto, then returns the latest version`() = runTest {
        val renamed = PhotoFixtures.firstPhoto.copy(title = "renamed")
        localDataSource.savePhotos(listOf(PhotoFixtures.firstPhoto))
        localDataSource.savePhotos(listOf(renamed))

        assertEquals(renamed, localDataSource.obtainPhoto(1))
    }

    @Test
    fun `given nothing deleted, when obtainDeletedPhotoIds, then returns an empty set`() = runTest {
        assertTrue(localDataSource.obtainDeletedPhotoIds().isEmpty())
    }

    @Test
    fun `given a saved photo, when markPhotoAsDeleted, then drops it from the cache and reports it as deleted`() = runTest {
        localDataSource.savePhotos(listOf(PhotoFixtures.firstPhoto, PhotoFixtures.secondPhoto))

        localDataSource.markPhotoAsDeleted(1)

        assertNull(localDataSource.obtainPhoto(1))
        assertEquals(PhotoFixtures.secondPhoto, localDataSource.obtainPhoto(2))
        assertEquals(setOf(1), localDataSource.obtainDeletedPhotoIds())
    }
}
