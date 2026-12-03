package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoDetailParamsTest {

    @Test
    fun `given a positive id, when created, then keeps it`() {
        assertEquals(7, PhotoDetailParams(photoId = 7).photoId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `given id zero, when created, then throws`() {
        PhotoDetailParams(photoId = 0)
    }
}
