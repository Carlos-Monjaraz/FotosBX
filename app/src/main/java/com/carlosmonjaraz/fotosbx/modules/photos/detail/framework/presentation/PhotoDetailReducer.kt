package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation

import com.carlosmonjaraz.fotosbx.core.arch.compose.Reducer
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DownloadPhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotoDetailParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DownloadPhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.GetPhotoDetailUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.mapper.toPhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import com.carlosmonjaraz.fotosbx.core.ui.model.toErrorUi
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEffect
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEvent
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PhotoDetailReducer(
    scope: CoroutineScope,
    private val getPhotoDetailUseCase: GetPhotoDetailUseCase,
    private val downloadPhotoUseCase: DownloadPhotoUseCase
) : Reducer<PhotoDetailState, PhotoDetailEvent, PhotoDetailEffect>(PhotoDetailState.initial(), scope) {

    override fun reduce(oldState: PhotoDetailState, event: PhotoDetailEvent) {
        when (event) {
            is PhotoDetailEvent.ObtainPhoto -> obtainPhoto(oldState, event.photoId)
            PhotoDetailEvent.Retry -> retry(oldState)
            PhotoDetailEvent.OnShareClicked -> sharePhoto(oldState)
            PhotoDetailEvent.OnDownloadClicked -> downloadPhoto(oldState)
        }
    }

    private fun obtainPhoto(oldState: PhotoDetailState, photoId: Int) {
        val alreadyRequested = oldState.photoId == photoId && (oldState.isLoading || oldState.photo != null)
        if (alreadyRequested) return
        if (photoId <= 0) {
            setState { it.copy(photoId = photoId, photo = null, isLoading = false, error = ErrorUi.NOT_FOUND) }
            return
        }
        load(photoId)
    }

    private fun retry(oldState: PhotoDetailState) {
        val photoId = oldState.photoId ?: return
        if (oldState.isLoading || photoId <= 0) return
        load(photoId)
    }

    private fun load(photoId: Int) {
        setState { it.copy(photoId = photoId, isLoading = true, error = null) }
        scope.launch {
            getPhotoDetailUseCase.execute(PhotoDetailParams(photoId = photoId))
                .catch { error -> setState { it.copy(isLoading = false, error = error.toErrorUi()) } }
                .collect { photo -> setState { it.copy(isLoading = false, photo = photo.toPhotoUi()) } }
        }
    }

    private fun sharePhoto(oldState: PhotoDetailState) {
        val photo = oldState.photo ?: return
        scope.launch {
            setEffect(PhotoDetailEffect.SharePhoto(title = photo.title, imageUrl = photo.imageUrl))
        }
    }

    private fun downloadPhoto(oldState: PhotoDetailState) {
        val photo = oldState.photo ?: return
        scope.launch {
            downloadPhotoUseCase.execute(DownloadPhotoParams(photoId = photo.id))
                .catch { setEffect(PhotoDetailEffect.ShowDownloadError) }
                .collect { setEffect(PhotoDetailEffect.ShowDownloadStarted) }
        }
    }
}
