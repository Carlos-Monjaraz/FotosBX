package com.carlosmonjaraz.fotosbx.core.arch

import com.carlosmonjaraz.fotosbx.BuildConfig

object EnvironmentVariables {
    const val CONNECTION_TIMEOUT = 30L
    const val READ_TIMEOUT = 60L
    const val WRITE_TIMEOUT = 60L
    const val HTTP_CACHE_DIRECTORY = "http_cache"
    const val HTTP_CACHE_SIZE_BYTES = 10L * 1024 * 1024
    const val BASE_URL = BuildConfig.BASE_URL
}
