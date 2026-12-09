package io.github.rabehx.securify.core.network.di

import android.util.Log
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.rabehx.securify.core.network.IntegrityNetworkDataSource
import io.github.rabehx.securify.core.network.NetworkConfig
import io.github.rabehx.securify.core.network.RetrofitIntegrityNetworkDataSource
import io.github.rabehx.securify.core.network.api.IntegrityApi
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideIntegrityNetworkDataSource(config: NetworkConfig): IntegrityNetworkDataSource {
        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            encodeDefaults = true
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(30.seconds)
            .readTimeout(30.seconds)
            .writeTimeout(30.seconds)
            .callTimeout(45.seconds)
            .apply {
                if (config.isDebug) {
                    addInterceptor(
                        HttpLoggingInterceptor { Log.d("OkHttp", it) }.apply {
                            level = HttpLoggingInterceptor.Level.BODY
                            redactHeader("Authorization")
                            redactHeader("Cookie")
                            redactHeader("Set-Cookie")
                        },
                    )
                }
            }
            .build()
        val candidateUrl = (config.apiUrl.trim().removeSuffix("/") + "/")
            .takeIf { config.apiUrl.isNotBlank() && it.toHttpUrlOrNull() != null }
            ?: "https://localhost/"
        val retrofit = Retrofit.Builder()
            // Retrofit needs a valid URL even when none or a malformed one is configured; the repository reports that case.
            .baseUrl(candidateUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(okHttp)
            .build()
        return RetrofitIntegrityNetworkDataSource(retrofit.create<IntegrityApi>())
    }
}
