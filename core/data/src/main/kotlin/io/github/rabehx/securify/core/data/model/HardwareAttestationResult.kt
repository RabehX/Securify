package io.github.rabehx.securify.core.data.model

import io.github.rabehx.securify.core.model.HardwareAttestation

sealed interface HardwareAttestationResult {
    data class Success(val attestation: HardwareAttestation) : HardwareAttestationResult
    data class Failure(val error: HardwareAttestationError) : HardwareAttestationResult
}

sealed interface HardwareAttestationError {
    data object Unsupported : HardwareAttestationError
    data class KeyStoreFailure(val details: String) : HardwareAttestationError
}
