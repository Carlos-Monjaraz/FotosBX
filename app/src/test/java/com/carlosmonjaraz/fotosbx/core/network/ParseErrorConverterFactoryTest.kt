package com.carlosmonjaraz.fotosbx.core.network

import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.model.PhotoResponse
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Converter
import retrofit2.Retrofit

class ParseErrorConverterFactoryTest {

    private val retrofit = Retrofit.Builder()
        .baseUrl("http://localhost/")
        .addConverterFactory(jsonConverterFactory())
        .build()

    private val photosConverter: Converter<ResponseBody, List<PhotoResponse>> =
        retrofit.responseBodyConverter(object : TypeToken<List<PhotoResponse>>() {}.type, emptyArray())

    @Test
    fun `given a valid body, when convert, then decodes it`() {
        val photos = photosConverter.convert(PhotoFixtures.PHOTOS_JSON.toResponseBody())

        assertEquals(listOf(PhotoFixtures.firstPhotoResponse, PhotoFixtures.secondPhotoResponse), photos)
    }

    @Test(expected = JsonParseException::class)
    fun `given an object where a list is expected, when convert, then throws JsonParseException`() {
        photosConverter.convert("""{"photos": []}""".toResponseBody())
    }
}
