package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.carlosmonjaraz.fotosbx.core.ui.theme.Dimens

private const val PULSE_MIN_ALPHA = 0.4f
private const val PULSE_MAX_ALPHA = 0.9f
private const val PULSE_DURATION_MS = 800
private const val SHORT_LINE_FRACTION = 0.6f

@Composable
fun PhotoItemPlaceholder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "placeholder")
    val alpha by transition.animateFloat(
        initialValue = PULSE_MIN_ALPHA,
        targetValue = PULSE_MAX_ALPHA,
        animationSpec = infiniteRepeatable(tween(PULSE_DURATION_MS), RepeatMode.Reverse),
        label = "placeholderAlpha"
    )
    val color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)
    val lineShape = RoundedCornerShape(Dimens.placeholderLineCornerRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall + Dimens.spacingExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(Dimens.placeholderLineHeight)
                    .clip(lineShape)
                    .background(color)
            )
            Box(
                Modifier
                    .fillMaxWidth(SHORT_LINE_FRACTION)
                    .height(Dimens.placeholderLineHeight)
                    .clip(lineShape)
                    .background(color)
            )
        }
        Box(
            Modifier
                .size(Dimens.thumbnailSize)
                .clip(RoundedCornerShape(Dimens.thumbnailCornerRadius))
                .background(color)
        )
    }
}
