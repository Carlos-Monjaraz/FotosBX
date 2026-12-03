package com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo

interface PhotoDownloaderContract {
    suspend fun download(photo: Photo)
}
