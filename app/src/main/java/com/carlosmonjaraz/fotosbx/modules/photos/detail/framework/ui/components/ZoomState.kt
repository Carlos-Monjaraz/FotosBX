package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center

@Stable
class ZoomState {

    var scale by mutableFloatStateOf(MIN_SCALE)
        private set

    var offset by mutableStateOf(Offset.Zero)
        private set

    var size by mutableStateOf(Size.Zero)

    val isZoomed: Boolean get() = scale > MIN_SCALE

    fun zoomTo(newScale: Float, focus: Offset = size.center) {
        val boundedScale = newScale.coerceIn(MIN_SCALE, MAX_SCALE)
        val focusFromCenter = focus - size.center
        val newOffset = focusFromCenter - (focusFromCenter - offset) * (boundedScale / scale)
        scale = boundedScale
        moveTo(newOffset)
    }

    fun panBy(delta: Offset) = moveTo(offset + delta)

    private fun moveTo(newOffset: Offset) {
        val maxX = size.width * (scale - 1f) / 2f
        val maxY = size.height * (scale - 1f) / 2f
        offset = Offset(
            x = newOffset.x.coerceIn(-maxX, maxX),
            y = newOffset.y.coerceIn(-maxY, maxY)
        )
    }

    companion object {
        const val MIN_SCALE = 1f
        const val DOUBLE_TAP_SCALE = 2.5f
        const val MAX_SCALE = 4f
    }
}
