package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.mapper

import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.PhotoEndPoint
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.model.PhotoResponse
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import okhttp3.Headers.Companion.headersOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class ExtensionTest {

    private val twoPhotos = listOf(PhotoFixtures.firstPhotoResponse, PhotoFixtures.secondPhotoResponse)

    @Test
    fun `given more items than loaded so far, when toPhotosPage, then has a next page and keeps the total`() {
        val page = responseOf(twoPhotos, totalCount = "5000").toPhotosPage(page = 1, pageSize = 2)

        assertEquals(listOf(PhotoFixtures.firstPhoto, PhotoFixtures.secondPhoto), page.photos)
        assertEquals(1, page.page)
        assertTrue(page.hasNextPage)
        assertEquals(5000, page.totalCount)
    }

    @Test
    fun `given the page that reaches the total, when toPhotosPage, then has no next page`() {
        val page = responseOf(twoPhotos, totalCount = "4").toPhotosPage(page = 2, pageSize = 2)

        assertFalse(page.hasNextPage)
    }

    @Test
    fun `given no total header and a full page, when toPhotosPage, then assumes a next page`() {
        val page = responseOf(twoPhotos, totalCount = null).toPhotosPage(page = 1, pageSize = 2)

        assertTrue(page.hasNextPage)
        assertNull(page.totalCount)
    }

    @Test
    fun `given no total header and a partial page, when toPhotosPage, then has no next page`() {
        val page = responseOf(twoPhotos, totalCount = null).toPhotosPage(page = 1, pageSize = 30)

        assertFalse(page.hasNextPage)
    }

    @Test
    fun `given an empty page, when toPhotosPage, then has no next page even if the total says otherwise`() {
        val page = responseOf(emptyList(), totalCount = "5000").toPhotosPage(page = 3, pageSize = 30)

        assertFalse(page.hasNextPage)
        assertTrue(page.photos.isEmpty())
    }

    @Test
    fun `given items without identifiers, when toPhotosPage, then drops them but still counts them for pagination`() {
        val withInvalid = listOf(PhotoFixtures.firstPhotoResponse, PhotoFixtures.secondPhotoResponse.copy(id = null))

        val page = responseOf(withInvalid, totalCount = "3").toPhotosPage(page = 1, pageSize = 2)

        assertEquals(listOf(PhotoFixtures.firstPhoto), page.photos)
        assertTrue(page.hasNextPage)
    }

    @Test
    fun `given an unparseable total header, when toPhotosPage, then falls back to the page size rule`() {
        val page = responseOf(twoPhotos, totalCount = "many").toPhotosPage(page = 1, pageSize = 2)

        assertTrue(page.hasNextPage)
        assertNull(page.totalCount)
    }

    private fun responseOf(body: List<PhotoResponse>, totalCount: String?): Response<List<PhotoResponse>> {
        val headers = totalCount?.let { headersOf(PhotoEndPoint.TOTAL_COUNT_HEADER, it) } ?: headersOf()
        return Response.success(body, headers)
    }
}
