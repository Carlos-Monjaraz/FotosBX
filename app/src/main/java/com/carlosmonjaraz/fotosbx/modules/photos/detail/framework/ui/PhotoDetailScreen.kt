package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.ui

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.min
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.carlosmonjaraz.fotosbx.R
import com.carlosmonjaraz.fotosbx.core.arch.compose.collectInLaunchedEffect
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.ui.sharePhoto
import com.carlosmonjaraz.fotosbx.core.ui.compose.component.ErrorContent
import com.carlosmonjaraz.fotosbx.core.ui.compose.component.LoadingContent
import com.carlosmonjaraz.fotosbx.core.ui.compose.rememberStoragePermissionRequest
import com.carlosmonjaraz.fotosbx.core.ui.model.ErrorUi
import com.carlosmonjaraz.fotosbx.core.ui.theme.AppTheme
import com.carlosmonjaraz.fotosbx.core.ui.theme.Dimens
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.PhotoDetailViewModel
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailEffect
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model.PhotoDetailState
import com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.ui.components.ZoomableBox
import kotlinx.coroutines.launch

private const val IMAGE_MAX_HEIGHT_FRACTION = 0.75f
private const val SQUARE_ASPECT_RATIO = 1f

@Composable
fun PhotoDetailActionableScreen(
    onNavigateBack: () -> Unit,
    viewModel: PhotoDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val downloadStartedMessage = stringResource(R.string.photo_download_started)
    val downloadErrorMessage = stringResource(R.string.photo_download_error)
    val downloadPermissionMessage = stringResource(R.string.photo_download_permission)

    val requestDownload = rememberStoragePermissionRequest(
        onGranted = viewModel::onDownloadClicked,
        onDenied = { snackbarScope.launch { snackbarHostState.showSnackbar(downloadPermissionMessage) } }
    )

    viewModel.effect.collectInLaunchedEffect { effect ->
        when (effect) {
            is PhotoDetailEffect.SharePhoto -> context.sharePhoto(
                title = effect.title,
                imageUrl = effect.imageUrl
            )
            PhotoDetailEffect.ShowDownloadStarted -> snackbarScope.launch {
                snackbarHostState.showSnackbar(downloadStartedMessage)
            }
            PhotoDetailEffect.ShowDownloadError -> snackbarScope.launch {
                snackbarHostState.showSnackbar(downloadErrorMessage)
            }
        }
    }

    PhotoDetailScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onRetry = viewModel::onRetry,
        onShareClicked = viewModel::onShareClicked,
        onDownloadClicked = requestDownload
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailScreen(
    modifier: Modifier = Modifier,
    state: PhotoDetailState,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit,
    onShareClicked: () -> Unit,
    onDownloadClicked: () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                title = { Text(text = detailTitle(state.photoId)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_navigate_back)
                        )
                    }
                },
                actions = {
                    if (state.photo != null) {
                        IconButton(onClick = onDownloadClicked) {
                            Icon(
                                painter = painterResource(R.drawable.ic_download),
                                contentDescription = stringResource(R.string.action_download)
                            )
                        }
                        IconButton(onClick = onShareClicked) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = stringResource(R.string.action_share)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            state.photo != null -> PhotoDetailContent(
                photo = state.photo,
                modifier = Modifier.padding(innerPadding)
            )
            state.error != null -> ErrorContent(
                error = state.error,
                onRetry = onRetry.takeUnless { state.error == ErrorUi.NOT_FOUND },
                modifier = Modifier.padding(innerPadding)
            )
            else -> LoadingContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun detailTitle(photoId: Int?): String =
    if (photoId != null && photoId > 0) {
        stringResource(R.string.photo_detail_title, photoId)
    } else {
        stringResource(R.string.photo_detail_title_generic)
    }

@Composable
private fun PhotoDetailContent(
    photo: PhotoUi,
    modifier: Modifier = Modifier
) {
    var aspectRatio by remember(photo.imageUrl) { mutableFloatStateOf(SQUARE_ASPECT_RATIO) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.spacingMedium)
    ) {
        val maxImageHeight = min(maxHeight * IMAGE_MAX_HEIGHT_FRACTION, Dimens.detailImageMaxSide)
        val imageWidth = min(min(maxWidth, Dimens.detailImageMaxSide), maxImageHeight * aspectRatio)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PhotoDetailImage(
                photo = photo,
                onAspectRatioKnown = { ratio -> aspectRatio = ratio },
                modifier = Modifier
                    .width(imageWidth)
                    .aspectRatio(aspectRatio)
            )
            Text(
                text = photo.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(imageWidth)
            )
        }
    }
}

@Composable
private fun PhotoDetailImage(
    photo: PhotoUi,
    onAspectRatioKnown: (ratio: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalPlatformContext.current
    val request = remember(context, photo.imageUrl, photo.thumbnailUrl) {
        ImageRequest.Builder(context)
            .data(photo.imageUrl)
            .placeholderMemoryCacheKey(photo.thumbnailUrl)
            .build()
    }
    var isWaitingForImage by remember(request) { mutableStateOf(true) }

    ZoomableBox(modifier = modifier) {
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            error = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
            onLoading = { loading -> isWaitingForImage = loading.painter == null },
            onSuccess = { success ->
                isWaitingForImage = false
                val size = success.painter.intrinsicSize
                if (size.isSpecified && size.width > 0f && size.height > 0f) {
                    onAspectRatioKnown(size.width / size.height)
                }
            },
            onError = { isWaitingForImage = false },
            modifier = Modifier.fillMaxSize()
        )
        if (isWaitingForImage) {
            CircularProgressIndicator(modifier = Modifier.size(Dimens.progressSmall))
        }
    }
}

private val previewPhoto = PhotoUi(
    id = 1,
    title = "Imagen de prueba",
    imageUrl = "https://picsum.photos/seed/1/600",
    thumbnailUrl = "https://picsum.photos/seed/1/150"
)

@Composable
private fun PhotoDetailScreenPreview(state: PhotoDetailState) {
    AppTheme(dynamicColor = false) {
        PhotoDetailScreen(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onRetry = {},
            onShareClicked = {},
            onDownloadClicked = {}
        )
    }
}

@Preview(name = "Loaded - light")
@Composable
private fun PhotoDetailLoadedLightPreview() =
    PhotoDetailScreenPreview(PhotoDetailState.initial().copy(photoId = 1, photo = previewPhoto))

@Preview(name = "Loaded - dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PhotoDetailLoadedDarkPreview() =
    PhotoDetailScreenPreview(PhotoDetailState.initial().copy(photoId = 1, photo = previewPhoto))

@Preview(name = "Landscape", widthDp = 800, heightDp = 360)
@Composable
private fun PhotoDetailLandscapePreview() =
    PhotoDetailScreenPreview(PhotoDetailState.initial().copy(photoId = 1, photo = previewPhoto))

@Preview(name = "Loading")
@Composable
private fun PhotoDetailLoadingPreview() =
    PhotoDetailScreenPreview(PhotoDetailState.initial().copy(photoId = 1, isLoading = true))

@Preview(name = "Error - dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PhotoDetailErrorPreview() =
    PhotoDetailScreenPreview(PhotoDetailState.initial().copy(photoId = 1, error = ErrorUi.CONNECTION))
