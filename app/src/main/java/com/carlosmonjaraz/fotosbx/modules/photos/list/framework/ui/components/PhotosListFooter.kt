package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.carlosmonjaraz.fotosbx.R
import com.carlosmonjaraz.fotosbx.core.ui.compose.messageRes
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import com.carlosmonjaraz.fotosbx.core.ui.theme.Dimens
import java.text.NumberFormat

@Composable
fun PhotosListFooter(
    isLoadingNextPage: Boolean,
    nextPageError: ErrorUi?,
    hasNextPage: Boolean,
    loadedCount: Int,
    onRetryNextPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimens.spacingMedium),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoadingNextPage -> CircularProgressIndicator(modifier = Modifier.size(Dimens.progressSmall))
            nextPageError != null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingExtraSmall)
            ) {
                Text(
                    text = stringResource(nextPageError.messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onRetryNextPage) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
            !hasNextPage -> Text(
                text = pluralStringResource(
                    R.plurals.photos_end_of_list,
                    loadedCount,
                    NumberFormat.getIntegerInstance().format(loadedCount)
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
