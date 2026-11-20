package io.github.rabehx.securify.core.data.integrity

import io.github.rabehx.securify.core.data.model.IntegrityError

/** Requests Play Integrity tokens. */
internal interface IntegrityTokenProvider {
    /** Prepares the token provider ahead of time so the first [requestToken] is faster. */
    suspend fun warmUp()

    /** @throws IntegrityException when no token can be produced. */
    suspend fun requestToken(requestHash: String): String
}

internal class IntegrityException(
    val error: IntegrityError,
    cause: Throwable? = null,
) : Exception(error.toString(), cause)
