package io.github.rabehx.securify.feature.home

import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain

data class HomeUiState(
    val domainReports: Map<SecurityDomain, ScanReport> = emptyMap(),
    val runningDomains: Set<SecurityDomain> = emptySet(),
    val failedDomains: Set<SecurityDomain> = emptySet(),
    val integrity: IntegrityUiState = IntegrityUiState.Idle,
    /** True briefly after a successful check, so the scan button can show a check mark. */
    val isScanCompleted: Boolean = false,
) {
    val isIntegrityRunning: Boolean
        get() = integrity is IntegrityUiState.Loading

    val isScanning: Boolean
        get() = isIntegrityRunning || runningDomains.isNotEmpty()

    val hasThreats: Boolean
        get() = domainReports.values.any { it.threats.isNotEmpty() }

    val overviewStatus: DeviceOverviewStatus
        get() {
            val verdict = (integrity as? IntegrityUiState.Verified)?.verdict
            return when {
                isScanning -> DeviceOverviewStatus.Scanning
                hasThreats -> DeviceOverviewStatus.ThreatsDetected
                integrity is IntegrityUiState.Failed -> DeviceOverviewStatus.Error
                verdict != null -> when {
                    verdict.meetsStrongIntegrity -> DeviceOverviewStatus.FullyProtected
                    verdict.meetsDeviceIntegrity -> DeviceOverviewStatus.DeviceProtected
                    verdict.meetsBasicIntegrity -> DeviceOverviewStatus.BasicProtection
                    else -> DeviceOverviewStatus.NotProtected
                }
                failedDomains.isNotEmpty() -> DeviceOverviewStatus.Error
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

sealed interface IntegrityUiState {
    data object Idle : IntegrityUiState
    data object Loading : IntegrityUiState
    data class Verified(val verdict: IntegrityVerdict) : IntegrityUiState
    data class Failed(val error: IntegrityError) : IntegrityUiState
}
