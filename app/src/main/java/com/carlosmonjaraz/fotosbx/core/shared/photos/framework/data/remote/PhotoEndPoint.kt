package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote

import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.model.PhotoResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PhotoEndPoint {

    @GET("photos")
    suspend fun obtainPhotos(
        @Query("_page") page: Int,
        @Query("_limit") limit: Int
    ): Response<List<PhotoResponse>>

    @GET("photos/{photoId}")
    suspend fun obtainPhoto(
        @Path("photoId") photoId: Int
    ): PhotoResponse

    @DELETE("photos/{photoId}")
    suspend fun deletePhoto(
        @Path("photoId") photoId: Int
    ): Response<Unit>

    companion object {
        const val TOTAL_COUNT_HEADER = "X-Total-Count"
    }
}
