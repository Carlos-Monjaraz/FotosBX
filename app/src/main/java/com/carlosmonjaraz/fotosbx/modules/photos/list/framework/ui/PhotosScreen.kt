package com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlosmonjaraz.fotosbx.R
import com.carlosmonjaraz.fotosbx.core.arch.compose.collectInLaunchedEffect
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.ui.compose.component.ErrorContent
import com.carlosmonjaraz.fotosbx.core.ui.compose.component.MessageContent
import com.carlosmonjaraz.fotosbx.core.ui.compose.errorUiMessages
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import com.carlosmonjaraz.fotosbx.core.ui.theme.AppTheme
import com.carlosmonjaraz.fotosbx.core.ui.theme.Dimens
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.PhotosViewModel
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosEffect
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.presentation.model.PhotosState
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components.DismissiblePhotoItem
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components.PhotoItemPlaceholder
import com.carlosmonjaraz.fotosbx.modules.photos.list.framework.ui.components.PhotosListFooter
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import java.text.NumberFormat

private const val LOAD_MORE_THRESHOLD = 5
private const val PLACEHOLDER_ITEMS = 8
private const val PHOTO_CONTENT_TYPE = "photo"
private const val FOOTER_KEY = "footer"

@Composable
fun PhotosActionableScreen(
    onNavigateToPhotoDetail: (photoId: Int) -> Unit,
    viewModel: PhotosViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val errorMessages = errorUiMessages()
    val deleteErrorMessage = stringResource(R.string.photo_delete_error)

    viewModel.effect.collectInLaunchedEffect { effect ->
        when (effect) {
            is PhotosEffect.NavigateToPhotoDetail -> onNavigateToPhotoDetail(effect.photoId)
            is PhotosEffect.ShowError -> snackbarScope.launch {
                snackbarHostState.showSnackbar(errorMessages.getValue(effect.error))
            }
            PhotosEffect.ShowDeleteError -> snackbarScope.launch {
                snackbarHostState.showSnackbar(deleteErrorMessage)
            }
        }
    }

    PhotosScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onPhotoClicked = viewModel::onPhotoClicked,
        onDeletePhoto = viewModel::onDeletePhoto,
        onUndoDeletePhoto = viewModel::onUndoDeletePhoto,
        onRetry = viewModel::onRetry,
        onRefresh = viewModel::onRefresh,
        onLoadNextPage = viewModel::onLoadNextPage,
        onRetryNextPage = viewModel::onRetryNextPage
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosScreen(
    state: PhotosState,
    snackbarHostState: SnackbarHostState,
    onPhotoClicked: (photoId: Int) -> Unit,
    onDeletePhoto: (photoId: Int) -> Unit,
    onUndoDeletePhoto: (photoId: Int) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    UndoDeleteSnackbarEffect(
        undoablePhotoId = state.undoablePhotoId,
        snackbarHostState = snackbarHostState,
        onUndo = onUndoDeletePhoto
    )

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { PhotosTopBar(totalCount = state.totalCount, scrollBehavior = scrollBehavior) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        when {
            state.photos.isNotEmpty() || state.hasNextPage -> {
                val layoutDirection = LocalLayoutDirection.current
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
                ) {
                    PhotosList(
                        state = state,
                        onPhotoClicked = onPhotoClicked,
                        onDeletePhoto = onDeletePhoto,
                        onLoadNextPage = onLoadNextPage,
                        onRetryNextPage = onRetryNextPage,
                        contentPadding = PaddingValues(
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            end = innerPadding.calculateEndPadding(layoutDirection),
                            bottom = innerPadding.calculateBottomPadding()
                        )
                    )
                }
            }
            state.error != null -> ErrorContent(
                error = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding)
            )
            state.isLoading || state.lastLoadedPage == 0 -> PhotosPlaceholderList(
                modifier = Modifier.padding(innerPadding)
            )
            else -> MessageContent(
                message = stringResource(R.string.photos_empty),
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhotosTopBar(
    totalCount: Int?,
    scrollBehavior: TopAppBarScrollBehavior
) {
    TopAppBar(
        title = {
            Column {
                Text(text = stringResource(R.string.photos_title))
                if (totalCount != null) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.photos_count,
                            totalCount,
                            NumberFormat.getIntegerInstance().format(totalCount)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        scrollBehavior = scrollBehavior
    )
}

@Composable
private fun UndoDeleteSnackbarEffect(
    undoablePhotoId: Int?,
    snackbarHostState: SnackbarHostState,
    onUndo: (photoId: Int) -> Unit
) {
    val message = stringResource(R.string.photo_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    val currentOnUndo by rememberUpdatedState(onUndo)
    LaunchedEffect(undoablePhotoId) {
        if (undoablePhotoId == null) return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Indefinite
        )
        if (result == SnackbarResult.ActionPerformed) currentOnUndo(undoablePhotoId)
    }
}

@Composable
private fun PhotosList(
    state: PhotosState,
    onPhotoClicked: (photoId: Int) -> Unit,
    onDeletePhoto: (photoId: Int) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    contentPadding: PaddingValues
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(listState = listState, onLoadNextPage = onLoadNextPage)

    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize()
    ) {
        items(items = state.photos, key = PhotoUi::id, contentType = { PHOTO_CONTENT_TYPE }) { photo ->
            Column(modifier = Modifier.animateItem()) {
                DismissiblePhotoItem(
                    photo = photo,
                    onClick = { onPhotoClicked(photo.id) },
                    onDelete = { onDeletePhoto(photo.id) }
                )
                HorizontalDivider(modifier = Modifier.padding(start = Dimens.spacingMedium))
            }
        }
        item(key = FOOTER_KEY, contentType = FOOTER_KEY) {
            PhotosListFooter(
                isLoadingNextPage = state.isLoadingNextPage,
                nextPageError = state.nextPageError,
                hasNextPage = state.hasNextPage,
                loadedCount = state.photos.size,
                onRetryNextPage = onRetryNextPage
            )
        }
    }
}

@Composable
private fun LoadMoreEffect(
    listState: LazyListState,
    onLoadNextPage: () -> Unit
) {
    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)
    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val isNearEnd = lastVisibleIndex >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
            isNearEnd to layoutInfo.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (isNearEnd, _) -> isNearEnd }
            .collect { currentOnLoadNextPage() }
    }
}

@Composable
private fun PhotosPlaceholderList(modifier: Modifier = Modifier) {
    val loadingDescription = stringResource(R.string.photos_loading)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { contentDescription = loadingDescription }
    ) {
        repeat(PLACEHOLDER_ITEMS) { PhotoItemPlaceholder() }
    }
}

private val previewPhotos = persistentListOf(
    PhotoUi(
        id = 1,
        title = "Imagen de prueba 1",
        imageUrl = "https://picsum.photos/seed/1/600",
        thumbnailUrl = "https://picsum.photos/seed/1/150"
    ),
    PhotoUi(
        id = 2,
        title = "Imagen de prueba 2",
        imageUrl = "https://picsum.photos/seed/2/600",
        thumbnailUrl = "https://picsum.photos/seed/2/150"
    ),
    PhotoUi(
        id = 3,
        title = "Imagen de prueba 3",
        imageUrl = "https://picsum.photos/seed/3/600",
        thumbnailUrl = "https://picsum.photos/seed/3/150"
    )
)

private val previewLoadedState = PhotosState.initial().copy(
    photos = previewPhotos,
    totalCount = 5000,
    hasNextPage = true,
    lastLoadedPage = 1,
    isLoadingNextPage = true
)

@Composable
private fun PhotosScreenPreview(state: PhotosState) {
    AppTheme(dynamicColor = false) {
        PhotosScreen(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onPhotoClicked = {},
            onDeletePhoto = {},
            onUndoDeletePhoto = {},
            onRetry = {},
            onRefresh = {},
            onLoadNextPage = {},
            onRetryNextPage = {}
        )
    }
}

@Preview(name = "Loaded - light")
@Composable
private fun PhotosScreenLoadedLightPreview() = PhotosScreenPreview(previewLoadedState)

@Preview(name = "Loaded - dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PhotosScreenLoadedDarkPreview() = PhotosScreenPreview(previewLoadedState)

@Preview(name = "Loading")
@Composable
private fun PhotosScreenLoadingPreview() = PhotosScreenPreview(PhotosState.initial().copy(isLoading = true))

@Preview(name = "Error - dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PhotosScreenErrorPreview() =
    PhotosScreenPreview(PhotosState.initial().copy(error = ErrorUi.CONNECTION, lastLoadedPage = 0))
