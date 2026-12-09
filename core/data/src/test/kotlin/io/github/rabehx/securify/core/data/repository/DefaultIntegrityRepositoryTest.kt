package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.securify.core.data.integrity.IntegrityException
import io.github.rabehx.securify.core.data.integrity.IntegrityTokenProvider
import io.github.rabehx.securify.core.data.model.IntegrityCheckResult
import io.github.rabehx.securify.core.data.model.IntegrityConfig
import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.data.model.PlayIntegrityFailure
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.network.IntegrityNetworkDataSource
import io.github.rabehx.securify.core.network.NetworkResponse
import io.github.rabehx.securify.core.network.model.DeviceIntegrity
import io.github.rabehx.securify.core.network.model.IntegrityRequest
import io.github.rabehx.securify.core.network.model.IntegrityResult
import io.github.rabehx.securify.core.network.model.RequestDetails
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Optional

class DefaultIntegrityRepositoryTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private val networkDataSource = FakeIntegrityNetworkDataSource()
    private val tokenProvider = FakeIntegrityTokenProvider()

    private fun repository(
        apiUrl: String = "https://integrity.example.com",
        provider: IntegrityTokenProvider? = tokenProvider,
    ) = DefaultIntegrityRepository(
        networkDataSource = networkDataSource,
        optionalTokenProvider = Optional.ofNullable(provider),
        integrityConfig = IntegrityConfig(
            serverUrl = apiUrl,
            cloudProjectNumber = 1L,
            packageName = "io.github.rabehx.securify",
        ),
        ioDispatcher = testDispatcher,
    )

    @Test
    fun `reports unsupported and NotAvailable when no token provider is bound in FOSS`() = testScope.runTest {
        val repo = repository(provider = null)

        assertFalse(repo.isSupported)
        repo.warmUp()
        assertEquals(IntegrityCheckResult.Failure(IntegrityError.NotAvailable), repo.checkIntegrity())
        assertEquals(0, tokenProvider.warmUps)
        assertEquals(0, tokenProvider.requests)
    }

    @Test
    fun `fails without contacting Google when no server is configured`() = testScope.runTest {
        val result = repository(apiUrl = "").checkIntegrity()

        assertEquals(IntegrityCheckResult.Failure(IntegrityError.ServerNotConfigured), result)
        assertEquals(0, tokenProvider.requests)
    }

    @Test
    fun `sends the token with the same request hash and returns the verdict`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = req.packageName,
                        requestHash = req.requestHash,
                    ),
                    deviceIntegrity = DeviceIntegrity(listOf(IntegrityResult.MEETS_DEVICE_INTEGRITY)),
                ),
            )
        }

        val result = repository().checkIntegrity()

        assertEquals(IntegrityCheckResult.Success(IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Device))), result)
        val request = networkDataSource.lastRequest!!
        assertEquals("token-for-${request.requestHash}", request.token)
        assertEquals("io.github.rabehx.securify", request.packageName)
    }

    @Test
    fun `request hashes are random`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = req.packageName,
                        requestHash = req.requestHash,
                    ),
                ),
            )
        }
        val repository = repository()

        repository.checkIntegrity()
        val first = networkDataSource.lastRequest!!.requestHash
        repository.checkIntegrity()

        assertTrue(first != networkDataSource.lastRequest!!.requestHash)
    }

    @Test
    fun `passes on typed Play Integrity errors`() = testScope.runTest {
        val error = IntegrityError.PlayIntegrity(PlayIntegrityFailure.NetworkError, code = -3)
        tokenProvider.error = error

        assertEquals(IntegrityCheckResult.Failure(error), repository().checkIntegrity())
    }

    @Test
    fun `maps an HTTP error`() = testScope.runTest {
        networkDataSource.response = NetworkResponse.HttpError(500, "Internal Server Error")

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.Http(500, "Internal Server Error")),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `maps an empty body response`() = testScope.runTest {
        networkDataSource.response = NetworkResponse.EmptyBody

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.EmptyResponse),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `maps an error reported by the server`() = testScope.runTest {
        networkDataSource.response = NetworkResponse.Success(IntegrityResult(error = "Token expired or revoked"))

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.Server("Token expired or revoked")),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `fails without contacting Google when server URL is not HTTPS`() = testScope.runTest {
        val result = repository(apiUrl = "http://integrity.example.com").checkIntegrity()

        assertEquals(IntegrityCheckResult.Failure(IntegrityError.InsecureServerUrl), result)
        assertEquals(0, tokenProvider.requests)
    }

    @Test
    fun `warmUp delegates to tokenProvider on IO dispatcher`() = testScope.runTest {
        repository().warmUp()

        assertEquals(1, tokenProvider.warmUps)
    }

    @Test
    fun `rejects response when requestDetails requestHash does not match`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = req.packageName,
                        requestHash = "tampered-hash",
                    ),
                ),
            )
        }

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.VerificationMismatch),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `rejects response when requestDetails packageName does not match`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = "com.other.app",
                        requestHash = req.requestHash,
                    ),
                ),
            )
        }

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.VerificationMismatch),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `rejects response when requestDetails is missing`() = testScope.runTest {
        networkDataSource.response = NetworkResponse.Success(
            IntegrityResult(deviceIntegrity = DeviceIntegrity(listOf(IntegrityResult.MEETS_STRONG_INTEGRITY))),
        )

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.VerificationMismatch),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `rejects response when requestDetails requestHash is null`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = req.packageName,
                        requestHash = null,
                    ),
                ),
            )
        }

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.VerificationMismatch),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `rejects response when requestDetails packageName is null`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = null,
                        requestHash = req.requestHash,
                    ),
                ),
            )
        }

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.VerificationMismatch),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `accepts response when requestDetails match request`() = testScope.runTest {
        networkDataSource.responseFactory = { req ->
            NetworkResponse.Success(
                IntegrityResult(
                    requestDetails = RequestDetails(
                        requestPackageName = req.packageName,
                        requestHash = req.requestHash,
                    ),
                    deviceIntegrity = DeviceIntegrity(listOf(IntegrityResult.MEETS_STRONG_INTEGRITY)),
                ),
            )
        }

        assertEquals(
            IntegrityCheckResult.Success(IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Strong))),
            repository().checkIntegrity(),
        )
    }

    @Test
    fun `maps an unexpected exception`() = testScope.runTest {
        networkDataSource.exception = IllegalStateException("socket closed")

        assertEquals(
            IntegrityCheckResult.Failure(IntegrityError.Unexpected("socket closed")),
            repository().checkIntegrity(),
        )
    }
}

private class FakeIntegrityNetworkDataSource : IntegrityNetworkDataSource {
    var response: NetworkResponse<IntegrityResult> = NetworkResponse.Success(IntegrityResult())
    var responseFactory: ((IntegrityRequest) -> NetworkResponse<IntegrityResult>)? = null
    var exception: Exception? = null
    var lastRequest: IntegrityRequest? = null

    override suspend fun verifyIntegrity(request: IntegrityRequest): NetworkResponse<IntegrityResult> {
        lastRequest = request
        exception?.let { throw it }
        return responseFactory?.invoke(request) ?: response
    }
}

private class FakeIntegrityTokenProvider : IntegrityTokenProvider {
    var error: IntegrityError? = null
    var requests = 0
    var warmUps = 0

    override suspend fun warmUp() {
        warmUps++
    }

    override suspend fun requestToken(requestHash: String): String {
        requests++
        error?.let { throw IntegrityException(it) }
        return "token-for-$requestHash"
    }
}
