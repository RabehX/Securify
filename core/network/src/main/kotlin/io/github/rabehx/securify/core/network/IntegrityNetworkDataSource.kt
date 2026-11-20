package io.github.rabehx.securify.core.network

import io.github.rabehx.securify.core.network.api.IntegrityApi
import io.github.rabehx.securify.core.network.model.IntegrityRequest
import io.github.rabehx.securify.core.network.model.IntegrityResult

sealed interface NetworkResponse<out T> {
    data class Success<T>(val body: T) : NetworkResponse<T>
    data class HttpError(val code: Int, val details: String) : NetworkResponse<Nothing>
    data object EmptyBody : NetworkResponse<Nothing>
}

interface IntegrityNetworkDataSource {
    suspend fun verifyIntegrity(request: IntegrityRequest): NetworkResponse<IntegrityResult>
}

internal class RetrofitIntegrityNetworkDataSource(
    private val api: IntegrityApi,
) : IntegrityNetworkDataSource {

    override suspend fun verifyIntegrity(request: IntegrityRequest): NetworkResponse<IntegrityResult> {
        val response = api.verifyIntegrity(request)
        if (!response.isSuccessful) {
            val details = response.errorBody()?.string()?.takeIf { it.isNotBlank() } ?: response.message()
            return NetworkResponse.HttpError(code = response.code(), details = details)
        }
        val body = response.body() ?: return NetworkResponse.EmptyBody
        return NetworkResponse.Success(body)
    }
}
