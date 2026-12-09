package io.github.rabehx.securify.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.data.model.HardwareAttestationError
import io.github.rabehx.securify.core.designsystem.component.AppStatusIconButton
import io.github.rabehx.securify.core.designsystem.component.ListItem
import io.github.rabehx.securify.core.designsystem.component.SegmentedList
import io.github.rabehx.securify.core.designsystem.component.StatusSeverity
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.feature.home.HardwareAttestationUiState
import io.github.rabehx.securify.feature.home.HomeUiState
import io.github.rabehx.securify.feature.home.IntegrityUiState

/** One row per security domain, followed by Hardware Key Attestation and (on `play`) Play Integrity. */
@Composable
fun DetectionList(
    uiState: HomeUiState,
    onScanDomain: (SecurityDomain) -> Unit,
    onCheckHardwareAttestation: () -> Unit,
    onCheckPlayIntegrity: () -> Unit,
    onShowDomainDetails: (SecurityDomain) -> Unit,
    onShowHardwareDetails: () -> Unit,
    onShowIntegrityDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showPlayIntegrity = uiState.isPlayIntegritySupported || uiState.integrity !is IntegrityUiState.Idle

    SegmentedList(modifier = modifier) {
        SecurityDomain.entries.forEach { domain ->
            item { DomainItem(domain, uiState, onScanDomain, onShowDomainDetails) }
        }
        item {
            HardwareAttestationItem(
                uiState = uiState,
                onCheckHardwareAttestation = onCheckHardwareAttestation,
                onShowHardwareDetails = onShowHardwareDetails,
            )
        }
        if (showPlayIntegrity) {
            item { PlayIntegrityItem(uiState, onCheckPlayIntegrity, onShowIntegrityDetails) }
        }
    }
}

@Composable
private fun DomainItem(
    domain: SecurityDomain,
    uiState: HomeUiState,
    onScanDomain: (SecurityDomain) -> Unit,
    onShowDomainDetails: (SecurityDomain) -> Unit,
) {
    val report = uiState.domainReports[domain]
    val threats = report?.threats?.size ?: 0
    val scanning = domain in uiState.runningDomains
    val failed = domain in uiState.failedDomains

    ListItem(
        title = domain.titleRes,
        subtitle = when {
            scanning -> stringResource(R.string.status_checking)
            failed -> stringResource(R.string.status_check_failed)
            report == null -> stringResource(domain.descriptionRes)
            threats > 0 -> pluralStringResource(R.plurals.threats_detected, threats, threats)
            else -> stringResource(R.string.all_clear)
        },
        trailingContent = {
            AppStatusIconButton(
                severity = when {
                    failed -> StatusSeverity.Error
                    report == null -> StatusSeverity.Idle
                    threats > 0 -> StatusSeverity.Error
                    else -> StatusSeverity.Success
                },
                onClick = { onScanDomain(domain) },
                contentDescription = domain.titleRes,
                loading = scanning,
            )
        },
        onClick = { if (report != null && !failed) onShowDomainDetails(domain) else onScanDomain(domain) },
    )
}

@Composable
private fun HardwareAttestationItem(
    uiState: HomeUiState,
    onCheckHardwareAttestation: () -> Unit,
    onShowHardwareDetails: () -> Unit,
) {
    val hw = uiState.hardwareAttestation

    ListItem(
        title = R.string.hardware_attestation,
        subtitle = when (hw) {
            HardwareAttestationUiState.Idle -> stringResource(R.string.hardware_attestation_desc)
            HardwareAttestationUiState.Loading -> stringResource(R.string.status_checking)
            is HardwareAttestationUiState.Failed -> hw.error.message()
            is HardwareAttestationUiState.Verified if hw.attestation.meetsStrongHardwareIntegrity ->
                stringResource(R.string.hardware_attestation_strong)
            is HardwareAttestationUiState.Verified if hw.attestation.meetsDeviceHardwareIntegrity ->
                stringResource(R.string.hardware_attestation_self_signed)
            is HardwareAttestationUiState.Verified ->
                stringResource(R.string.hardware_attestation_untrusted)
        },
        trailingContent = {
            AppStatusIconButton(
                severity = when (hw) {
                    HardwareAttestationUiState.Idle, HardwareAttestationUiState.Loading -> StatusSeverity.Idle
                    is HardwareAttestationUiState.Failed if hw.error is HardwareAttestationError.Unsupported ->
                        StatusSeverity.Idle
                    is HardwareAttestationUiState.Failed -> StatusSeverity.Error
                    is HardwareAttestationUiState.Verified if hw.attestation.meetsDeviceHardwareIntegrity ->
                        StatusSeverity.Success
                    is HardwareAttestationUiState.Verified -> StatusSeverity.Error
                },
                onClick = onCheckHardwareAttestation,
                contentDescription = R.string.hardware_attestation,
                loading = hw is HardwareAttestationUiState.Loading,
            )
        },
        onClick = {
            if (hw is HardwareAttestationUiState.Verified) onShowHardwareDetails() else onCheckHardwareAttestation()
        },
    )
}

@Composable
private fun PlayIntegrityItem(
    uiState: HomeUiState,
    onCheckPlayIntegrity: () -> Unit,
    onShowIntegrityDetails: () -> Unit,
) {
    val integrity = uiState.integrity

    ListItem(
        title = R.string.play_integrity,
        subtitle = when (integrity) {
            IntegrityUiState.Idle -> stringResource(R.string.play_integrity_desc)
            IntegrityUiState.Loading -> stringResource(R.string.integrity_requesting)
            is IntegrityUiState.Failed -> integrity.error.message()
            is IntegrityUiState.Verified if integrity.verdict.meetsStrongIntegrity -> stringResource(R.string.integrity_strong)
            is IntegrityUiState.Verified if integrity.verdict.meetsDeviceIntegrity -> stringResource(R.string.integrity_device)
            is IntegrityUiState.Verified if integrity.verdict.meetsBasicIntegrity -> stringResource(R.string.integrity_basic)
            is IntegrityUiState.Verified -> stringResource(R.string.integrity_failed)
        },
        trailingContent = {
            AppStatusIconButton(
                severity = when (integrity) {
                    IntegrityUiState.Idle, IntegrityUiState.Loading -> StatusSeverity.Idle
                    is IntegrityUiState.Failed -> StatusSeverity.Error
                    is IntegrityUiState.Verified if integrity.verdict.meetsBasicIntegrity -> StatusSeverity.Success
                    is IntegrityUiState.Verified -> StatusSeverity.Error
                },
                onClick = onCheckPlayIntegrity,
                contentDescription = R.string.play_integrity,
                loading = integrity is IntegrityUiState.Loading,
            )
        },
        onClick = { if (integrity is IntegrityUiState.Verified) onShowIntegrityDetails() else onCheckPlayIntegrity() },
    )
}
