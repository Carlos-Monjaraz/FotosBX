package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.mapper

import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoToPhotoUiMapperTest {

    private val mapper = PhotoToPhotoUiMapper()

    @Test
    fun `given a photo, when map, then keeps id and urls and capitalizes the title`() {
        val result = mapper.map(PhotoFixtures.firstPhoto)

        assertEquals(
            PhotoUi(
                id = 1,
                title = "Accusamus beatae ad facilis cum similique qui sunt",
                imageUrl = "https://picsum.photos/seed/1/600",
                thumbnailUrl = "https://picsum.photos/seed/1/150"
            ),
            result
        )
    }

    @Test
    fun `given a title with surrounding spaces, when map, then trims it before capitalizing`() {
        val result = mapper.map(PhotoFixtures.firstPhoto.copy(title = "  natus nisi omnis  "))

        assertEquals("Natus nisi omnis", result.title)
    }

    @Test
    fun `given a blank title, when map, then returns an empty title`() {
        val result = mapper.map(PhotoFixtures.firstPhoto.copy(title = "   "))

        assertEquals("", result.title)
    }

    @Test
    fun `given a list of photos, when toPhotoUiList, then maps every photo keeping the order`() {
        val result = listOf(PhotoFixtures.secondPhoto, PhotoFixtures.firstPhoto).toPhotoUiList()

        assertEquals(listOf(2, 1), result.map { it.id })
        assertEquals("Reprehenderit est deserunt velit ipsam", result.first().title)
    }
}
