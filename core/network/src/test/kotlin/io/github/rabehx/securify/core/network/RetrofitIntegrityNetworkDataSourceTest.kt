package io.github.rabehx.securify.core.network

import io.github.rabehx.securify.core.network.api.IntegrityApi
import io.github.rabehx.securify.core.network.model.IntegrityRequest
import io.github.rabehx.securify.core.network.model.IntegrityResult
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class RetrofitIntegrityNetworkDataSourceTest {

    private val request = IntegrityRequest(token = "tok", packageName = "io.github.rabehx.securify", requestHash = "hash")

    @Test
    fun `returns Success when HTTP response has a body`() = runTest {
        val expected = IntegrityResult(error = null)
        val dataSource = RetrofitIntegrityNetworkDataSource(FakeIntegrityApi(Response.success(expected)))

        assertEquals(NetworkResponse.Success(expected), dataSource.verifyIntegrity(request))
    }

    @Test
    fun `returns EmptyBody when HTTP response is successful with null body`() = runTest {
        val dataSource = RetrofitIntegrityNetworkDataSource(FakeIntegrityApi(Response.success(null)))

        assertEquals(NetworkResponse.EmptyBody, dataSource.verifyIntegrity(request))
    }

    @Test
    fun `returns HttpError with error body details when request fails`() = runTest {
        val errorResponse = Response.error<IntegrityResult>(502, "Bad Gateway".toResponseBody())
        val dataSource = RetrofitIntegrityNetworkDataSource(FakeIntegrityApi(errorResponse))

        assertEquals(NetworkResponse.HttpError(code = 502, details = "Bad Gateway"), dataSource.verifyIntegrity(request))
    }

    @Test
    fun `falls back to HTTP status message when error body is blank`() = runTest {
        val errorResponse = Response.error<IntegrityResult>(500, "   ".toResponseBody())
        val dataSource = RetrofitIntegrityNetworkDataSource(FakeIntegrityApi(errorResponse))

        assertEquals(NetworkResponse.HttpError(code = 500, details = errorResponse.message()), dataSource.verifyIntegrity(request))
    }
}

private class FakeIntegrityApi(
    private val response: Response<IntegrityResult>,
) : IntegrityApi {
    override suspend fun verifyIntegrity(request: IntegrityRequest): Response<IntegrityResult> = response
}
