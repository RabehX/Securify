package io.github.rabehx.securify.core.network.api

import io.github.rabehx.securify.core.network.model.IntegrityRequest
import io.github.rabehx.securify.core.network.model.IntegrityResult
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface IntegrityApi {
    @POST("api/check")
    suspend fun verifyIntegrity(
        @Body request: IntegrityRequest,
    ): Response<IntegrityResult>
}

