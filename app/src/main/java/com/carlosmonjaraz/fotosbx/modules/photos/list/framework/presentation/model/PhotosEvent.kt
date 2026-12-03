package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.arch.compose.UiEvent

@Immutable
sealed class PhotosEvent : UiEvent {
    data object ObtainPhotos : PhotosEvent()
    data object Retry : PhotosEvent()
    data object Refresh : PhotosEvent()
    data object LoadNextPage : PhotosEvent()
    data object RetryNextPage : PhotosEvent()
    data class OnPhotoClicked(val photoId: Int) : PhotosEvent()
    data class OnDeletePhoto(val photoId: Int) : PhotosEvent()
    data class UndoDeletePhoto(val photoId: Int) : PhotosEvent()
}
