package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.local

import android.app.DownloadManager
import android.os.Environment
import androidx.core.net.toUri
import com.carlosmonjaraz.fotosbx.core.shared.photos.data.datasource.local.PhotoDownloaderContract
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo

class PhotoDownloader(private val downloadManager: DownloadManager) : PhotoDownloaderContract {

    override suspend fun download(photo: Photo) {
        val fileName = "fotosbx_${photo.id}.jpg"
        val request = DownloadManager.Request(photo.imageUrl.toUri())
            .setTitle(fileName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, fileName)
        downloadManager.enqueue(request)
    }
}
