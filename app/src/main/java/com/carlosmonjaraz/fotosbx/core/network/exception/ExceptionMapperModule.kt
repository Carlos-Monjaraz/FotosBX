package com.carlosmonjaraz.fotosbx.core.network.exception

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
object ExceptionMapperModule {

    @Provides
    fun providesThrowableToAppExceptionMapper(): ThrowableToAppExceptionMapper =
        ThrowableToAppExceptionMapper()
}
