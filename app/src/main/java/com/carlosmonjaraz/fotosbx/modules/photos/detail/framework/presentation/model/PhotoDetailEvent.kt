package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.arch.compose.UiEvent

@Immutable
sealed class PhotoDetailEvent : UiEvent {
    data class ObtainPhoto(val photoId: Int) : PhotoDetailEvent()
    data object Retry : PhotoDetailEvent()
    data object OnShareClicked : PhotoDetailEvent()
    data object OnDownloadClicked : PhotoDetailEvent()
}
