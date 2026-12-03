package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DeletePhotoParamsTest {

    @Test
    fun `given a positive id, when created, then keeps it`() {
        assertEquals(7, DeletePhotoParams(photoId = 7).photoId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `given a negative id, when created, then throws`() {
        DeletePhotoParams(photoId = -1)
    }
}
