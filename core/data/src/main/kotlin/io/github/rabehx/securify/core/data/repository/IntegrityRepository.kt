package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.securify.core.common.di.IoDispatcher
import io.github.rabehx.securify.core.data.integrity.IntegrityException
import io.github.rabehx.securify.core.data.integrity.IntegrityTokenProvider
import io.github.rabehx.securify.core.data.model.IntegrityCheckResult
import io.github.rabehx.securify.core.data.model.IntegrityConfig
import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.data.model.asExternalModel
import io.github.rabehx.securify.core.network.IntegrityNetworkDataSource
import io.github.rabehx.securify.core.network.NetworkResponse
import io.github.rabehx.securify.core.network.model.IntegrityRequest
import io.github.rabehx.securify.core.network.model.IntegrityResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.Optional
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.jvm.optionals.getOrNull

interface IntegrityRepository {
    /** True when a Play Integrity token provider is bound in this build flavor. */
    val isSupported: Boolean
        get() = true

    /** Prepares Play Integrity in the background so the first check is faster. */
    suspend fun warmUp()

    /** Gets an integrity token from Google Play and has the verification server decode it. */
    suspend fun checkIntegrity(): IntegrityCheckResult
}

@Singleton
internal class DefaultIntegrityRepository @Inject constructor(
    private val networkDataSource: IntegrityNetworkDataSource,
    private val optionalTokenProvider: Optional<IntegrityTokenProvider>,
    private val integrityConfig: IntegrityConfig,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : IntegrityRepository {

    private val secureRandom = SecureRandom()

    override val isSupported: Boolean
        get() = optionalTokenProvider.isPresent

    override suspend fun warmUp() = withContext(ioDispatcher) {
        optionalTokenProvider.getOrNull()?.warmUp() ?: Unit
    }

    override suspend fun checkIntegrity(): IntegrityCheckResult = withContext(ioDispatcher) {
        val tokenProvider = optionalTokenProvider.getOrNull()
            ?: return@withContext IntegrityCheckResult.Failure(IntegrityError.NotAvailable)
        if (integrityConfig.serverUrl.isBlank()) {
            return@withContext IntegrityCheckResult.Failure(IntegrityError.ServerNotConfigured)
        }
        if (!integrityConfig.serverUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext IntegrityCheckResult.Failure(IntegrityError.InsecureServerUrl)
        }
        try {
            val requestHash = newRequestHash()
            val request = IntegrityRequest(
                token = tokenProvider.requestToken(requestHash),
                packageName = integrityConfig.packageName,
                requestHash = requestHash,
            )
            networkDataSource.verifyIntegrity(request).toCheckResult(
                expectedPackageName = integrityConfig.packageName,
                expectedRequestHash = requestHash,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IntegrityException) {
            IntegrityCheckResult.Failure(e.error)
        } catch (e: Exception) {
            IntegrityCheckResult.Failure(IntegrityError.Unexpected(e.message ?: e::class.java.simpleName))
        }
    }

    /** A random single-use value that ties the token to this one request, to stop replays. */
    private fun newRequestHash(): String = ByteArray(32).also(secureRandom::nextBytes).toHexString()
}

private fun NetworkResponse<IntegrityResult>.toCheckResult(
    expectedPackageName: String,
    expectedRequestHash: String,
): IntegrityCheckResult = when (this) {
    is NetworkResponse.HttpError -> IntegrityCheckResult.Failure(IntegrityError.Http(code, details))
    NetworkResponse.EmptyBody -> IntegrityCheckResult.Failure(IntegrityError.EmptyResponse)
    is NetworkResponse.Success -> {
        val serverError = body.error
        when {
            !serverError.isNullOrBlank() -> IntegrityCheckResult.Failure(IntegrityError.Server(serverError))
            !body.matchesRequest(expectedPackageName, expectedRequestHash) ->
                IntegrityCheckResult.Failure(IntegrityError.VerificationMismatch)
            else -> IntegrityCheckResult.Success(body.asExternalModel())
        }
    }
}

private fun IntegrityResult.matchesRequest(
    expectedPackageName: String,
    expectedRequestHash: String,
): Boolean {
    val details = requestDetails ?: return false
    return details.requestPackageName == expectedPackageName &&
        details.requestHash == expectedRequestHash
}
