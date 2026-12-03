package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.launch

@Composable
fun ZoomableBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val zoomState = remember { ZoomState() }
    val scope = rememberCoroutineScope()
    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        zoomState.zoomTo(zoomState.scale * zoomChange)
        zoomState.panBy(panChange)
    }

    Box(
        contentAlignment = Alignment.Center,
        content = content,
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { size -> zoomState.size = size.toSize() }
            .pointerInput(zoomState) {
                detectTapGestures(
                    onDoubleTap = { position ->
                        val targetScale = if (zoomState.isZoomed) ZoomState.MIN_SCALE else ZoomState.DOUBLE_TAP_SCALE
                        scope.launch {
                            animate(initialValue = zoomState.scale, targetValue = targetScale) { scale, _ ->
                                zoomState.zoomTo(newScale = scale, focus = position)
                            }
                        }
                    }
                )
            }
            .transformable(state = transformableState, canPan = { zoomState.isZoomed })
            .graphicsLayer {
                scaleX = zoomState.scale
                scaleY = zoomState.scale
                translationX = zoomState.offset.x
                translationY = zoomState.offset.y
            }
    )
}
