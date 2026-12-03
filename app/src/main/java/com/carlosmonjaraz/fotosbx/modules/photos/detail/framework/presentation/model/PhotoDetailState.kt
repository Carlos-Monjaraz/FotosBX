package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.arch.compose.UiState
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi

@Immutable
data class PhotoDetailState(
    val photoId: Int?,
    val photo: PhotoUi?,
    val isLoading: Boolean,
    val error: ErrorUi?
) : UiState {

    companion object {
        fun initial(): PhotoDetailState = PhotoDetailState(
            photoId = null,
            photo = null,
            isLoading = false,
            error = null
        )
    }
}
