package io.github.rabehx.securify.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.rabehx.securify.core.common.di.ApplicationScope
import io.github.rabehx.securify.core.common.di.IoDispatcher
import io.github.rabehx.securify.core.datastore.UserPreferences
import io.github.rabehx.securify.core.datastore.UserPreferencesDataSource
import io.github.rabehx.securify.core.datastore.UserPreferencesSerializer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.plus
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideUserPreferencesDataSource(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
        @ApplicationScope scope: CoroutineScope,
    ): UserPreferencesDataSource = UserPreferencesDataSource(
        DataStoreFactory.create(
            serializer = UserPreferencesSerializer,
            corruptionHandler = ReplaceFileCorruptionHandler { UserPreferences() },
            scope = scope + ioDispatcher,
            produceFile = { context.dataStoreFile("user_preferences.pb") },
        ),
    )
}
