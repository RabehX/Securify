package io.github.rabehx.securify.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class IntegrityRequest(
    val token: String,
    val packageName: String? = null,
    val requestHash: String? = null,
)
