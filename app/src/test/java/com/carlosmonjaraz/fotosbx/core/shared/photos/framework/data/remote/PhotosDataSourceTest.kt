package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote

import app.cash.turbine.test
import com.carlosmonjaraz.fotosbx.core.arch.exception.AppException
import com.carlosmonjaraz.fotosbx.core.network.exception.ThrowableToAppExceptionMapper
import com.carlosmonjaraz.fotosbx.core.network.jsonConverterFactory
import com.carlosmonjaraz.fotosbx.core.shared.photos.testdata.PhotoFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

class PhotosDataSourceTest {

    private val server = MockWebServer()
    private lateinit var dataSource: PhotosDataSource

    @Before
    fun setUp() {
        server.start()
        val httpClient = OkHttpClient.Builder()
            .retryOnConnectionFailure(false)
            .callTimeout(5, TimeUnit.SECONDS)
            .build()
        val endPoint = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(httpClient)
            .addConverterFactory(jsonConverterFactory())
            .build()
            .create(PhotoEndPoint::class.java)
        dataSource = PhotosDataSource(endPoint, ThrowableToAppExceptionMapper())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    // Fails fast instead of hanging the build when the request never reaches the server.
    private fun takeRequest() = requireNotNull(server.takeRequest(1, TimeUnit.SECONDS)) {
        "No request reached the server"
    }

    @Test
    fun `given a page, when obtainPhotos, then requests the paginated photos endpoint`() = runTest {
        server.enqueue(MockResponse().setBody(PhotoFixtures.PHOTOS_JSON))

        dataSource.obtainPhotos(page = 2, pageSize = 20).first()

        assertEquals("/photos?_page=2&_limit=20", takeRequest().path)
    }

    @Test
    fun `given a successful response, when obtainPhotos, then parses photos and pagination header`() = runTest {
        server.enqueue(
            MockResponse()
                .setBody(PhotoFixtures.PHOTOS_JSON)
                .addHeader(PhotoEndPoint.TOTAL_COUNT_HEADER, "5000")
        )

        dataSource.obtainPhotos(page = 1, pageSize = 2).test {
            assertEquals(PhotoFixtures.firstPage, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `given a server error, when obtainPhotos, then emits Http with the status code`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        dataSource.obtainPhotos(page = 1, pageSize = 2).test {
            val error = awaitError()
            assertTrue(error is AppException.Http)
            assertEquals(500, (error as AppException.Http).code)
        }
    }

    @Test
    fun `given a body with the wrong shape, when obtainPhotos, then emits InvalidResponse`() = runTest {
        server.enqueue(MockResponse().setBody("""{"photos": []}"""))

        dataSource.obtainPhotos(page = 1, pageSize = 2).test {
            assertTrue(awaitError() is AppException.InvalidResponse)
        }
    }

    @Test
    fun `given a malformed body, when obtainPhotos, then emits InvalidResponse instead of Connection`() = runTest {
        server.enqueue(MockResponse().setBody("""[{"id": 1 "title": "missing comma"}]"""))

        dataSource.obtainPhotos(page = 1, pageSize = 2).test {
            assertTrue(awaitError() is AppException.InvalidResponse)
        }
    }

    @Test
    fun `given the connection drops, when obtainPhotos, then emits Connection`() = runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        dataSource.obtainPhotos(page = 1, pageSize = 2).test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }

    @Test
    fun `given a photo id, when obtainPhoto, then requests it and maps the photo`() = runTest {
        server.enqueue(MockResponse().setBody(PhotoFixtures.PHOTO_JSON))

        dataSource.obtainPhoto(photoId = 1).test {
            assertEquals(PhotoFixtures.firstPhoto, awaitItem())
            awaitComplete()
        }
        assertEquals("/photos/1", takeRequest().path)
    }

    @Test
    fun `given a photo without identifiers, when obtainPhoto, then emits InvalidResponse`() = runTest {
        server.enqueue(MockResponse().setBody(PhotoFixtures.PHOTO_WITHOUT_ID_JSON))

        dataSource.obtainPhoto(photoId = 9).test {
            assertTrue(awaitError() is AppException.InvalidResponse)
        }
    }

    @Test
    fun `given a photo that does not exist, when obtainPhoto, then emits Http 404`() = runTest {
        server.enqueue(MockResponse().setResponseCode(404).setBody("{}"))

        dataSource.obtainPhoto(photoId = 9999).test {
            val error = awaitError()
            assertTrue(error is AppException.Http)
            assertEquals(404, (error as AppException.Http).code)
        }
    }

    @Test
    fun `given a photo id, when deletePhoto, then sends DELETE for that photo and completes`() = runTest {
        server.enqueue(MockResponse().setBody("{}"))

        dataSource.deletePhoto(photoId = 7).test {
            assertEquals(Unit, awaitItem())
            awaitComplete()
        }
        val request = takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("/photos/7", request.path)
    }

    @Test
    fun `given the server rejects it, when deletePhoto, then emits Http with the status code`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        dataSource.deletePhoto(photoId = 7).test {
            val error = awaitError()
            assertTrue(error is AppException.Http)
            assertEquals(500, (error as AppException.Http).code)
        }
    }

    @Test
    fun `given the connection drops, when deletePhoto, then emits Connection`() = runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        dataSource.deletePhoto(photoId = 7).test {
            assertTrue(awaitError() is AppException.Connection)
        }
    }
}
