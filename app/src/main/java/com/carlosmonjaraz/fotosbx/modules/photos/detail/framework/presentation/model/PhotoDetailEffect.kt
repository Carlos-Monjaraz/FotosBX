package com.carlosmonjaraz.fotosbx.modules.photos.detail.framework.presentation.model

import androidx.compose.runtime.Immutable
import com.carlosmonjaraz.fotosbx.core.arch.compose.UiEffect

@Immutable
sealed class PhotoDetailEffect : UiEffect {
    data class SharePhoto(val title: String, val imageUrl: String) : PhotoDetailEffect()
    data object ShowDownloadStarted : PhotoDetailEffect()
    data object ShowDownloadError : PhotoDetailEffect()
}
