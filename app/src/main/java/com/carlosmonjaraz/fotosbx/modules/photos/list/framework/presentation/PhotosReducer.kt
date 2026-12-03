package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation

import com.carlosmonjaraz.fotosbx.core.arch.compose.Reducer
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.DeletePhotoParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPageParams
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.DeletePhotoUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.usecase.ObtainPhotosUseCase
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.mapper.toPhotoUiList
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.model.toErrorUi
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PendingDeletion
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEffect
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEvent
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class PhotosReducer(
    scope: CoroutineScope,
    private val obtainPhotosUseCase: ObtainPhotosUseCase,
    private val deletePhotoUseCase: DeletePhotoUseCase
) : Reducer<PhotosState, PhotosEvent, PhotosEffect>(PhotosState.initial(), scope) {

    private var loadJob: Job? = null
    private var undoJob: Job? = null

    override fun reduce(oldState: PhotosState, event: PhotosEvent) {
        when (event) {
            PhotosEvent.ObtainPhotos, PhotosEvent.Retry -> obtainFirstPage(oldState)
            PhotosEvent.Refresh -> refresh(oldState)
            PhotosEvent.LoadNextPage -> loadNextPage(oldState)
            PhotosEvent.RetryNextPage -> retryNextPage(oldState)
            is PhotosEvent.OnPhotoClicked -> navigateToPhotoDetail(event.photoId)
            is PhotosEvent.OnDeletePhoto -> deletePhoto(oldState, event.photoId)
            is PhotosEvent.UndoDeletePhoto -> undoDeletePhoto(oldState, event.photoId)
        }
    }

    private fun obtainFirstPage(oldState: PhotosState) {
        if (oldState.isLoading || oldState.photos.isNotEmpty()) return
        setState { it.copy(isLoading = true, error = null) }
        loadJob = scope.launch {
            obtainPhotosUseCase.execute(PhotosPageParams())
                .catch { error -> setState { it.copy(isLoading = false, error = error.toErrorUi()) } }
                .collect { page ->
                    setState { it.withFirstPage(page).copy(isLoading = false) }
                    loadNextPageIfEmpty()
                }
        }
    }

    private fun refresh(oldState: PhotosState) {
        if (oldState.isLoading || oldState.isRefreshing) return
        loadJob?.cancel()
        setState { it.copy(isRefreshing = true, isLoadingNextPage = false, nextPageError = null) }
        loadJob = scope.launch {
            obtainPhotosUseCase.execute(PhotosPageParams())
                .catch { error ->
                    setState { it.copy(isRefreshing = false) }
                    setEffect(PhotosEffect.ShowError(error.toErrorUi()))
                }
                .collect { page ->
                    setState { it.withFirstPage(page).copy(isRefreshing = false) }
                    loadNextPageIfEmpty()
                }
        }
    }

    private fun loadNextPage(oldState: PhotosState) {
        val canLoad = oldState.hasNextPage && oldState.nextPageError == null && !oldState.isBusy()
        if (!canLoad) return
        requestNextPage(page = oldState.lastLoadedPage + 1)
    }

    private fun loadNextPageIfEmpty() {
        if (state.value.photos.isEmpty()) loadNextPage(state.value)
    }

    private fun retryNextPage(oldState: PhotosState) {
        if (oldState.nextPageError == null || oldState.isBusy()) return
        requestNextPage(page = oldState.lastLoadedPage + 1)
    }

    private fun requestNextPage(page: Int) {
        setState { it.copy(isLoadingNextPage = true, nextPageError = null) }
        loadJob = scope.launch {
            obtainPhotosUseCase.execute(PhotosPageParams(page = page))
                .catch { error ->
                    setState { it.copy(isLoadingNextPage = false, nextPageError = error.toErrorUi()) }
                }
                .collect { photosPage ->
                    setState { it.withNextPage(photosPage).copy(isLoadingNextPage = false) }
                    loadNextPageIfEmpty()
                }
        }
    }

    private fun navigateToPhotoDetail(photoId: Int) {
        scope.launch { setEffect(PhotosEffect.NavigateToPhotoDetail(photoId)) }
    }

    private fun deletePhoto(oldState: PhotosState, photoId: Int) {
        if (oldState.photos.none { it.id == photoId }) return
        undoJob?.cancel()
        oldState.undoablePhotoId?.let(::commitDeletion)
        setState { it.withPhotoPendingDeletion(photoId).copy(undoablePhotoId = photoId) }
        undoJob = scope.launch {
            delay(UNDO_WINDOW)
            commitDeletion(photoId)
        }
    }

    private fun undoDeletePhoto(oldState: PhotosState, photoId: Int) {
        if (oldState.undoablePhotoId != photoId) return
        undoJob?.cancel()
        setState { it.withPhotoRestored(photoId).copy(undoablePhotoId = null) }
    }

    private fun commitDeletion(photoId: Int) {
        val pendingDeletion = state.value.pendingDeletions[photoId] ?: return
        if (pendingDeletion.isCommitting) return
        setState {
            it.withPendingDeletion(photoId, pendingDeletion.copy(isCommitting = true))
                .copy(undoablePhotoId = it.undoablePhotoId.takeUnless { undoableId -> undoableId == photoId })
        }
        scope.launch {
            deletePhotoUseCase.execute(DeletePhotoParams(photoId = photoId))
                .catch { _ ->
                    setState { it.withPhotoRestored(photoId) }
                    setEffect(PhotosEffect.ShowDeleteError)
                }
                .collect { setState { it.withPendingDeletion(photoId, null) } }
        }
    }

    companion object {
        val UNDO_WINDOW: Duration = 5.seconds
    }
}

private fun PhotosState.isBusy(): Boolean = isLoading || isRefreshing || isLoadingNextPage

private fun PhotosState.withFirstPage(page: PhotosPage): PhotosState = copy(
    photos = page.photos.toPhotoUiList().withoutPendingDeletions(this),
    totalCount = page.totalCount?.minus(pendingDeletions.size),
    hasNextPage = page.hasNextPage,
    lastLoadedPage = page.page,
    error = null,
    nextPageError = null
)

private fun PhotosState.withNextPage(page: PhotosPage): PhotosState = copy(
    photos = (photos + page.photos.toPhotoUiList().withoutPendingDeletions(this))
        .distinctBy(PhotoUi::id)
        .toImmutableList(),
    totalCount = page.totalCount?.minus(pendingDeletions.size) ?: totalCount,
    hasNextPage = page.hasNextPage,
    lastLoadedPage = page.page
)

private fun List<PhotoUi>.withoutPendingDeletions(state: PhotosState) =
    filterNot { photo -> photo.id in state.pendingDeletions }.toImmutableList()

private fun PhotosState.withPhotoPendingDeletion(photoId: Int): PhotosState {
    val index = photos.indexOfFirst { it.id == photoId }
    if (index == -1) return this
    return copy(
        photos = photos.toPersistentList().removeAt(index),
        totalCount = totalCount?.minus(1),
        pendingDeletions = pendingDeletions.toPersistentMap()
            .put(photoId, PendingDeletion(photo = photos[index], index = index, isCommitting = false))
    )
}

private fun PhotosState.withPhotoRestored(photoId: Int): PhotosState {
    val pendingDeletion = pendingDeletions[photoId] ?: return this
    val restoredState = withPendingDeletion(photoId, null)
    if (photos.any { it.id == photoId }) return restoredState
    val index = pendingDeletion.index.coerceAtMost(photos.size)
    return restoredState.copy(
        photos = photos.toPersistentList().add(index, pendingDeletion.photo),
        totalCount = totalCount?.plus(1)
    )
}

private fun PhotosState.withPendingDeletion(photoId: Int, pendingDeletion: PendingDeletion?): PhotosState {
    val deletions = pendingDeletions.toPersistentMap()
    return copy(
        pendingDeletions = if (pendingDeletion == null) {
            deletions.remove(photoId)
        } else {
            deletions.put(photoId, pendingDeletion)
        }
    )
}
