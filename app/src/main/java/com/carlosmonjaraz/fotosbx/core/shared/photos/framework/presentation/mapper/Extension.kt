package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.mapper

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.presentation.model.PhotoUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

private val photoUiMapper = PhotoToPhotoUiMapper()

fun Photo.toPhotoUi(): PhotoUi = photoUiMapper.map(this)

fun List<Photo>.toPhotoUiList(): ImmutableList<PhotoUi> = photoUiMapper.mapCollection(this).toImmutableList()
