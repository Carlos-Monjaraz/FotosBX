package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotosPageParamsTest {

    @Test
    fun `given no arguments, when created, then starts at the first page with the default size`() {
        val params = PhotosPageParams()

        assertEquals(PhotosPageParams.FIRST_PAGE, params.page)
        assertEquals(PhotosPageParams.DEFAULT_PAGE_SIZE, params.pageSize)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `given page zero, when created, then throws`() {
        PhotosPageParams(page = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `given page size zero, when created, then throws`() {
        PhotosPageParams(pageSize = 0)
    }
}
