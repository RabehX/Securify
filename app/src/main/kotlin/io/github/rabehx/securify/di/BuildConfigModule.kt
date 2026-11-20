package io.github.rabehx.securify.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.rabehx.securify.BuildConfig
import io.github.rabehx.securify.core.data.model.IntegrityConfig

/** Hands the build-time settings in [BuildConfig] to the core modules, which cannot read it. */
@Module
@InstallIn(SingletonComponent::class)
object BuildConfigModule {

    @Provides
    fun provideIntegrityConfig(): IntegrityConfig = IntegrityConfig(
        serverUrl = BuildConfig.API_URL,
        cloudProjectNumber = BuildConfig.CLOUD_PROJECT_NUMBER,
        packageName = BuildConfig.APPLICATION_ID,
        logHttpTraffic = BuildConfig.DEBUG,
    )
}
