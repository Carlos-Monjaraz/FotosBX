package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation

import com.carlosmonjaraz.fotosbx.core.arch.compose.BaseViewModel
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEffect
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEvent
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PhotosViewModel @Inject constructor(
    reducer: PhotosReducer
) : BaseViewModel<PhotosState, PhotosEvent, PhotosEffect>(reducer) {

    init {
        sendEvent(PhotosEvent.ObtainPhotos)
    }

    fun onRetry() = sendEvent(PhotosEvent.Retry)

    fun onRefresh() = sendEvent(PhotosEvent.Refresh)

    fun onLoadNextPage() = sendEvent(PhotosEvent.LoadNextPage)

    fun onRetryNextPage() = sendEvent(PhotosEvent.RetryNextPage)

    fun onPhotoClicked(photoId: Int) = sendEvent(PhotosEvent.OnPhotoClicked(photoId))

    fun onDeletePhoto(photoId: Int) = sendEvent(PhotosEvent.OnDeletePhoto(photoId))

    fun onUndoDeletePhoto(photoId: Int) = sendEvent(PhotosEvent.UndoDeletePhoto(photoId))
}
