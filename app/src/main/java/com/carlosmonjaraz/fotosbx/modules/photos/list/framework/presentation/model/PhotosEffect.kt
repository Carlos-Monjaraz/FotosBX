package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.arch.compose.UiEffect
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi

@Immutable
sealed class PhotosEffect : UiEffect {
    data class NavigateToPhotoDetail(val photoId: Int) : PhotosEffect()
    data class ShowError(val error: ErrorUi) : PhotosEffect()
    data object ShowDeleteError : PhotosEffect()
}
