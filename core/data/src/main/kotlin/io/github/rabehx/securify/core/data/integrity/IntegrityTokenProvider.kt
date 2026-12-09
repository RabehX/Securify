package io.github.rabehx.securify.core.data.integrity

import io.github.rabehx.securify.core.data.model.IntegrityError

/**
 * Requests Play Integrity tokens when a proprietary token provider is bound (the `play` flavor).
 * Absent in `foss` builds so no Google Play or GMS client libraries are linked.
 */
interface IntegrityTokenProvider {
    /** Prepares the token provider ahead of time so the first [requestToken] is faster. */
    suspend fun warmUp()

    /** @throws IntegrityException when no token can be produced. */
    suspend fun requestToken(requestHash: String): String
}

class IntegrityException(
    val error: IntegrityError,
    cause: Throwable? = null,
) : Exception(error.toString(), cause)
