package io.github.rabehx.securify.core.data.model

data class IntegrityConfig(
    val serverUrl: String,
    val cloudProjectNumber: Long,
    val packageName: String,
    val logHttpTraffic: Boolean = false,
)
