package io.github.rabehx.securify.feature.home

import io.github.rabehx.securify.core.data.model.HardwareAttestationError
import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.model.HardwareAttestation
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain

data class HomeUiState(
    val domainReports: Map<SecurityDomain, ScanReport> = emptyMap(),
    val runningDomains: Set<SecurityDomain> = emptySet(),
    val failedDomains: Set<SecurityDomain> = emptySet(),
    val hardwareAttestation: HardwareAttestationUiState = HardwareAttestationUiState.Idle,
    val integrity: IntegrityUiState = IntegrityUiState.Idle,
    val isPlayIntegritySupported: Boolean = false,
    /** True briefly after a successful check, so the scan button can show a check mark. */
    val isScanCompleted: Boolean = false,
) {
    val isHardwareAttestationRunning: Boolean
        get() = hardwareAttestation is HardwareAttestationUiState.Loading

    val isIntegrityRunning: Boolean
        get() = integrity is IntegrityUiState.Loading

    val isScanning: Boolean
        get() = isIntegrityRunning || isHardwareAttestationRunning || runningDomains.isNotEmpty()

    val hasThreats: Boolean
        get() = domainReports.values.any { it.threats.isNotEmpty() }

    val hasResults: Boolean
        get() = domainReports.isNotEmpty() ||
            hardwareAttestation is HardwareAttestationUiState.Verified ||
            integrity is IntegrityUiState.Verified

    val hasScanError: Boolean
        get() = failedDomains.isNotEmpty() ||
            integrity is IntegrityUiState.Failed ||
            (hardwareAttestation is HardwareAttestationUiState.Failed &&
                hardwareAttestation.error !is HardwareAttestationError.Unsupported)

    val overviewStatus: DeviceOverviewStatus
        get() {
            val verdict = (integrity as? IntegrityUiState.Verified)?.verdict
            val hardware = (hardwareAttestation as? HardwareAttestationUiState.Verified)?.attestation
            return when {
                isScanning -> DeviceOverviewStatus.Scanning
                hasThreats -> DeviceOverviewStatus.ThreatsDetected
                integrity is IntegrityUiState.Failed -> DeviceOverviewStatus.Error
                hardwareAttestation is HardwareAttestationUiState.Failed &&
                    hardwareAttestation.error !is HardwareAttestationError.Unsupported -> DeviceOverviewStatus.Error
                failedDomains.isNotEmpty() -> DeviceOverviewStatus.Error
                hardware != null && !hardware.meetsDeviceHardwareIntegrity -> DeviceOverviewStatus.NotProtected
                verdict != null -> when {
                    verdict.meetsStrongIntegrity -> DeviceOverviewStatus.FullyProtected
                    verdict.meetsDeviceIntegrity -> DeviceOverviewStatus.DeviceProtected
                    verdict.meetsBasicIntegrity -> DeviceOverviewStatus.BasicProtection
                    else -> DeviceOverviewStatus.NotProtected
                }
                hardware != null -> when {
                    hardware.meetsStrongHardwareIntegrity &&
                        domainReports.size == SecurityDomain.entries.size -> DeviceOverviewStatus.FullyProtected
                    hardware.meetsDeviceHardwareIntegrity -> DeviceOverviewStatus.DeviceProtected
                    else -> DeviceOverviewStatus.NotProtected
                }
                domainReports.size == SecurityDomain.entries.size -> DeviceOverviewStatus.DeviceProtected
                else -> DeviceOverviewStatus.Idle
            }
        }
}

enum class DeviceOverviewStatus {
    Idle,
    Scanning,
    FullyProtected,
    DeviceProtected,
    BasicProtection,
    ThreatsDetected,
    NotProtected,
    Error,
}

sealed interface HardwareAttestationUiState {
    data object Idle : HardwareAttestationUiState
    data object Loading : HardwareAttestationUiState
    data class Verified(val attestation: HardwareAttestation) : HardwareAttestationUiState
    data class Failed(val error: HardwareAttestationError) : HardwareAttestationUiState
}

sealed interface IntegrityUiState {
    data object Idle : IntegrityUiState
    data object Loading : IntegrityUiState
    data class Verified(val verdict: IntegrityVerdict) : IntegrityUiState
    data class Failed(val error: IntegrityError) : IntegrityUiState
}
