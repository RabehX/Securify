package io.github.rabehx.securify.di

import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import io.github.rabehx.securify.AppInitializer
import io.github.rabehx.securify.ads.Ads

/**
 * What a flavor may add to the app. The play flavor provides these from `src/play`;
 * foss provides nothing, so it gets no [Ads] and an empty set of initializers.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class FlavorModule {

    /** Inject as `Optional<Ads>`. */
    @BindsOptionalOf
    abstract fun optionalAds(): Ads

    @Multibinds
    abstract fun appInitializers(): Set<AppInitializer>
}
