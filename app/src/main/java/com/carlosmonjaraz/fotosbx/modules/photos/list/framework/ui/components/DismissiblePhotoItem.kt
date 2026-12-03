package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.carlosmonjaraz.fotosbx.R
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DismissiblePhotoItem(
    photo: PhotoUi,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnDelete by rememberUpdatedState(onDelete)
    val density = LocalDensity.current
    val positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold
    val dismissState = remember {
        SwipeToDismissBoxState(
            initialValue = SwipeToDismissBoxValue.Settled,
            density = density,
            confirmValueChange = { value ->
                val isDelete = value == SwipeToDismissBoxValue.EndToStart
                if (isDelete) currentOnDelete()
                isDelete
            },
            positionalThreshold = positionalThreshold
        )
    }
    val deleteLabel = stringResource(R.string.action_delete)

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = { DeleteBackground() },
        modifier = modifier.semantics {
            customActions = listOf(CustomAccessibilityAction(deleteLabel) { currentOnDelete(); true })
        }
    ) {
        PhotoItem(
            photo = photo,
            onClick = onClick,
            modifier = Modifier.background(MaterialTheme.colorScheme.background)
        )
    }
}

@Composable
private fun DeleteBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = Dimens.spacingLarge),
        contentAlignment = Alignment.CenterEnd
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}
