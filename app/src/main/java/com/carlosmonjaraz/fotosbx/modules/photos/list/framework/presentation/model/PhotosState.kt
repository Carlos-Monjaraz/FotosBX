package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.arch.compose.UiState
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

@Immutable
data class PhotosState(
    val photos: ImmutableList<PhotoUi>,
    val totalCount: Int?,
    val isLoading: Boolean,
    val isRefreshing: Boolean,
    val isLoadingNextPage: Boolean,
    val hasNextPage: Boolean,
    val lastLoadedPage: Int,
    val error: ErrorUi?,
    val nextPageError: ErrorUi?,
    val pendingDeletions: ImmutableMap<Int, PendingDeletion>,
    val undoablePhotoId: Int?
) : UiState {

    companion object {
        fun initial(): PhotosState = PhotosState(
            photos = persistentListOf(),
            totalCount = null,
            isLoading = false,
            isRefreshing = false,
            isLoadingNextPage = false,
            hasNextPage = false,
            lastLoadedPage = 0,
            error = null,
            nextPageError = null,
            pendingDeletions = persistentMapOf(),
            undoablePhotoId = null
        )
    }
}
