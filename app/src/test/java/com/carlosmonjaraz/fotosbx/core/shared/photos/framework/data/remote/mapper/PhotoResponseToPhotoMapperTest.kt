package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.mapper

import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhotoResponseToPhotoMapperTest {

    private val mapper = PhotoResponseToPhotoMapper()

    @Test
    fun `given a complete response, when map, then maps every field`() {
        assertEquals(PhotoFixtures.firstPhoto, mapper.map(PhotoFixtures.firstPhotoResponse))
    }

    @Test
    fun `given a response without id, when map, then returns null`() {
        assertNull(mapper.map(PhotoFixtures.firstPhotoResponse.copy(id = null)))
    }

    @Test
    fun `given a response with a non positive id, when map, then returns null`() {
        assertNull(mapper.map(PhotoFixtures.firstPhotoResponse.copy(id = 0)))
    }

    @Test
    fun `given a response without album id, when map, then keeps the photo`() {
        assertEquals(PhotoFixtures.firstPhoto, mapper.map(PhotoFixtures.firstPhotoResponse.copy(albumId = null)))
    }

    @Test
    fun `given a response without texts, when map, then uses empty strings`() {
        val response = PhotoFixtures.firstPhotoResponse.copy(title = null, url = null, thumbnailUrl = null)

        val photo = mapper.map(response)

        assertEquals("", photo?.title)
        assertEquals("", photo?.imageUrl)
        assertEquals("", photo?.thumbnailUrl)
    }
}
