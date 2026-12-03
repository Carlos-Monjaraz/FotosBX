package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.carlosmonjaraz.fotosbx.R
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.theme.Dimens

private const val TITLE_MAX_LINES = 2

@Composable
fun PhotoItem(
    photo: PhotoUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = stringResource(R.string.photos_open_detail), onClick = onClick)
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall + Dimens.spacingExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
    ) {
        Text(
            text = photo.title,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = TITLE_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        PhotoThumbnail(url = photo.thumbnailUrl)
    }
}

@Composable
private fun PhotoThumbnail(url: String) {
    val shape = RoundedCornerShape(Dimens.thumbnailCornerRadius)
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = placeholder,
        modifier = Modifier
            .size(Dimens.thumbnailSize)
            .clip(shape)
            .border(Dimens.thumbnailBorderWidth, MaterialTheme.colorScheme.primary, shape)
    )
}
