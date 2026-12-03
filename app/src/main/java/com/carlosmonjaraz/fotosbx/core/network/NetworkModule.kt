package com.carlosmonjaraz.fotosbx.core.network

import android.content.Context
import com.carlosmonjaraz.fotosbx.BuildConfig
import com.carlosmonjaraz.fotosbx.core.arch.EnvironmentVariables
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object NetworkModule {

    @Singleton
    @Provides
    fun providesHttpCache(@ApplicationContext context: Context): Cache = Cache(
        directory = File(context.cacheDir, EnvironmentVariables.HTTP_CACHE_DIRECTORY),
        maxSize = EnvironmentVariables.HTTP_CACHE_SIZE_BYTES
    )

    @Singleton
    @Provides
    fun providesHttpClient(httpCache: Cache): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .cache(httpCache)
            .connectTimeout(EnvironmentVariables.CONNECTION_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(EnvironmentVariables.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(EnvironmentVariables.WRITE_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Singleton
    @Provides
    fun providesRetrofit(httpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(EnvironmentVariables.BASE_URL)
            .client(httpClient)
            .addConverterFactory(jsonConverterFactory())
            .build()
}
