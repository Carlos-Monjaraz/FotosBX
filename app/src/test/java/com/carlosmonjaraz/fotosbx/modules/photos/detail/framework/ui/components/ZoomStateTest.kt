package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoomStateTest {

    private val zoomState = ZoomState().apply { size = Size(width = 1000f, height = 1000f) }

    @Test
    fun `given the image is not zoomed, when zoomTo a point, then that point stays in place`() {
        val focus = Offset(x = 200f, y = 700f)

        zoomState.zoomTo(newScale = 2f, focus = focus)

        assertTrue(zoomState.isZoomed)
        assertEquals(Offset(x = 300f, y = -200f), zoomState.offset)
    }

    @Test
    fun `given the image is zoomed, when zoomTo the minimum scale, then it goes back to the center`() {
        zoomState.zoomTo(newScale = 2f, focus = Offset(x = 200f, y = 700f))

        zoomState.zoomTo(newScale = ZoomState.MIN_SCALE, focus = Offset(x = 900f, y = 100f))

        assertFalse(zoomState.isZoomed)
        assertEquals(0f, zoomState.offset.getDistance(), 0.01f)
    }

    @Test
    fun `when zoomTo a scale out of range, then it stays within the limits`() {
        zoomState.zoomTo(newScale = 10f)
        assertEquals(ZoomState.MAX_SCALE, zoomState.scale, 0f)

        zoomState.zoomTo(newScale = 0.1f)
        assertEquals(ZoomState.MIN_SCALE, zoomState.scale, 0f)
    }

    @Test
    fun `given the image is zoomed, when panBy past the edge, then it stops at the edge`() {
        zoomState.zoomTo(newScale = 2f)

        zoomState.panBy(Offset(x = 5000f, y = -5000f))

        assertEquals(Offset(x = 500f, y = -500f), zoomState.offset)
    }

    @Test
    fun `given the image is not zoomed, when panBy, then it does not move`() {
        zoomState.panBy(Offset(x = 100f, y = 100f))

        assertEquals(0f, zoomState.offset.getDistance(), 0f)
    }
}
