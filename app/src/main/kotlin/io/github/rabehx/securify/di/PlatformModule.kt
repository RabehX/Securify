package io.github.rabehx.securify.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.rabehx.securify.core.data.repository.LanguageRepository
import io.github.rabehx.securify.platform.AppCompatLanguageRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformModule {

    @Binds
    internal abstract fun bindsLanguageRepository(repository: AppCompatLanguageRepository): LanguageRepository
}
