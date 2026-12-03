package com.carlosmonjaraz.fotosbx.core.arch.coroutine

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object CoroutineModule {

    @Provides
    @Singleton
    fun providesCoroutineDispatchers(): CoroutineDispatcherProviderContract =
        CoroutineDispatcherProvider()
}
