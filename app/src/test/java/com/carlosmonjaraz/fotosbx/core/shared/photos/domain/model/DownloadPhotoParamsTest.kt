package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DownloadPhotoParamsTest {

    @Test
    fun `given a positive id, when created, then keeps it`() {
        assertEquals(7, DownloadPhotoParams(photoId = 7).photoId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `given a negative id, when created, then throws`() {
        DownloadPhotoParams(photoId = -1)
    }
}
