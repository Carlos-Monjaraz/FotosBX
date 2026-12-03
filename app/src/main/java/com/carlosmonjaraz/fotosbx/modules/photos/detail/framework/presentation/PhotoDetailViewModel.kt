package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.carlosmonjaraz.fotosbx.core.arch.compose.BaseViewModel
import com.carlosmonjaraz.fotosbx.core.navigation.model.PhotoDetailRoute
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEffect
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEvent
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    reducer: PhotoDetailReducer
) : BaseViewModel<PhotoDetailState, PhotoDetailEvent, PhotoDetailEffect>(reducer) {

    init {
        val route = savedStateHandle.toRoute<PhotoDetailRoute>()
        sendEvent(PhotoDetailEvent.ObtainPhoto(photoId = route.photoId))
    }

    fun onRetry() = sendEvent(PhotoDetailEvent.Retry)

    fun onShareClicked() = sendEvent(PhotoDetailEvent.OnShareClicked)

    fun onDownloadClicked() = sendEvent(PhotoDetailEvent.OnDownloadClicked)
}
