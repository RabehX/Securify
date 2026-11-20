package io.github.rabehx.securify.core.data.integrity

import android.content.Context
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.StandardIntegrityException
import com.google.android.play.core.integrity.StandardIntegrityManager.PrepareIntegrityTokenRequest
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenProvider
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenRequest
import com.google.android.play.core.integrity.model.StandardIntegrityErrorCode
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.rabehx.securify.core.data.model.IntegrityConfig
import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.data.model.PlayIntegrityFailure
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Uses the Standard Play Integrity API, which keeps a prepared token provider between requests. */
@Singleton
internal class PlayIntegrityTokenProvider @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val config: IntegrityConfig,
) : IntegrityTokenProvider {

    private val integrityManager by lazy { IntegrityManagerFactory.createStandard(context) }
    private val mutex = Mutex()
    private var tokenProvider: StandardIntegrityTokenProvider? = null

    override suspend fun warmUp() {
        if (config.cloudProjectNumber <= 0L) return
        try {
            tokenProvider()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best effort only: requestToken reports the real error later.
        }
    }

    override suspend fun requestToken(requestHash: String): String {
        if (config.cloudProjectNumber <= 0L) {
            throw IntegrityException(IntegrityError.CloudProjectNotConfigured)
        }
        return try {
            request(tokenProvider(), requestHash)
        } catch (e: StandardIntegrityException) {
            // A prepared provider expires eventually. Prepare a new one and try once more.
            if (e.errorCode != StandardIntegrityErrorCode.INTEGRITY_TOKEN_PROVIDER_INVALID) throw e.toIntegrityException()
            try {
                request(tokenProvider(refresh = true), requestHash)
            } catch (retryError: StandardIntegrityException) {
                throw retryError.toIntegrityException()
            }
        }
    }

    private suspend fun request(provider: StandardIntegrityTokenProvider, requestHash: String): String =
        provider.request(
            StandardIntegrityTokenRequest.builder()
                .setRequestHash(requestHash)
                .build(),
        ).await().token()

    private suspend fun tokenProvider(refresh: Boolean = false): StandardIntegrityTokenProvider =
        mutex.withLock {
            tokenProvider?.takeUnless { refresh } ?: prepareTokenProvider().also { tokenProvider = it }
        }

    private suspend fun prepareTokenProvider(): StandardIntegrityTokenProvider =
        try {
            integrityManager.prepareIntegrityToken(
                PrepareIntegrityTokenRequest.builder()
                    .setCloudProjectNumber(config.cloudProjectNumber)
                    .build(),
            ).await()
        } catch (e: StandardIntegrityException) {
            throw e.toIntegrityException()
        }
}

private fun StandardIntegrityException.toIntegrityException() = IntegrityException(
    error = IntegrityError.PlayIntegrity(playIntegrityFailure(errorCode), errorCode),
    cause = this,
)

private fun playIntegrityFailure(code: Int): PlayIntegrityFailure = when (code) {
    StandardIntegrityErrorCode.API_NOT_AVAILABLE -> PlayIntegrityFailure.ApiNotAvailable
    StandardIntegrityErrorCode.PLAY_STORE_NOT_FOUND -> PlayIntegrityFailure.PlayStoreNotFound
    StandardIntegrityErrorCode.NETWORK_ERROR -> PlayIntegrityFailure.NetworkError
    StandardIntegrityErrorCode.APP_NOT_INSTALLED -> PlayIntegrityFailure.AppNotInstalled
    StandardIntegrityErrorCode.PLAY_SERVICES_NOT_FOUND -> PlayIntegrityFailure.PlayServicesNotFound
    StandardIntegrityErrorCode.APP_UID_MISMATCH -> PlayIntegrityFailure.AppUidMismatch
    StandardIntegrityErrorCode.TOO_MANY_REQUESTS -> PlayIntegrityFailure.TooManyRequests
    StandardIntegrityErrorCode.CANNOT_BIND_TO_SERVICE -> PlayIntegrityFailure.CannotBindToService
    StandardIntegrityErrorCode.GOOGLE_SERVER_UNAVAILABLE -> PlayIntegrityFailure.GoogleServerUnavailable
    StandardIntegrityErrorCode.PLAY_STORE_VERSION_OUTDATED -> PlayIntegrityFailure.PlayStoreVersionOutdated
    StandardIntegrityErrorCode.PLAY_SERVICES_VERSION_OUTDATED -> PlayIntegrityFailure.PlayServicesVersionOutdated
    StandardIntegrityErrorCode.CLOUD_PROJECT_NUMBER_IS_INVALID -> PlayIntegrityFailure.CloudProjectNumberIsInvalid
    StandardIntegrityErrorCode.REQUEST_HASH_TOO_LONG -> PlayIntegrityFailure.RequestHashTooLong
    StandardIntegrityErrorCode.CLIENT_TRANSIENT_ERROR -> PlayIntegrityFailure.ClientTransientError
    StandardIntegrityErrorCode.INTEGRITY_TOKEN_PROVIDER_INVALID -> PlayIntegrityFailure.IntegrityTokenProviderInvalid
    StandardIntegrityErrorCode.INTERNAL_ERROR -> PlayIntegrityFailure.InternalError
    else -> PlayIntegrityFailure.Unknown
}
