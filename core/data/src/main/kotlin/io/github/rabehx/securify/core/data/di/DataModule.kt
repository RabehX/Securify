package io.github.rabehx.securify.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.rabehx.securify.core.data.integrity.IntegrityTokenProvider
import io.github.rabehx.securify.core.data.integrity.PlayIntegrityTokenProvider
import io.github.rabehx.securify.core.data.model.IntegrityConfig
import io.github.rabehx.securify.core.data.repository.AppCompatLanguageRepository
import io.github.rabehx.securify.core.data.repository.AssetLegalDocumentRepository
import io.github.rabehx.securify.core.data.repository.DefaultIntegrityRepository
import io.github.rabehx.securify.core.data.repository.DefaultUserDataRepository
import io.github.rabehx.securify.core.data.repository.IntegrityRepository
import io.github.rabehx.securify.core.data.repository.LanguageRepository
import io.github.rabehx.securify.core.data.repository.LegalDocumentRepository
import io.github.rabehx.securify.core.data.repository.ReiSecurityScanRepository
import io.github.rabehx.securify.core.data.repository.SecurityScanRepository
import io.github.rabehx.securify.core.data.repository.UserDataRepository
import io.github.rabehx.securify.core.network.NetworkConfig

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    internal abstract fun bindsUserDataRepository(repository: DefaultUserDataRepository): UserDataRepository

    @Binds
    internal abstract fun bindsLanguageRepository(repository: AppCompatLanguageRepository): LanguageRepository

    @Binds
    internal abstract fun bindsLegalDocumentRepository(repository: AssetLegalDocumentRepository): LegalDocumentRepository

    @Binds
    internal abstract fun bindsIntegrityRepository(repository: DefaultIntegrityRepository): IntegrityRepository

    @Binds
    internal abstract fun bindsSecurityScanRepository(repository: ReiSecurityScanRepository): SecurityScanRepository

    @Binds
    internal abstract fun bindsIntegrityTokenProvider(provider: PlayIntegrityTokenProvider): IntegrityTokenProvider

    companion object {
        /** The network module only needs the server; the app configures it through [IntegrityConfig]. */
        @Provides
        fun providesNetworkConfig(config: IntegrityConfig): NetworkConfig = object : NetworkConfig {
            override val apiUrl = config.serverUrl
            override val isDebug = config.logHttpTraffic
        }
    }
}
