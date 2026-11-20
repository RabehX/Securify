package io.github.rabehx.securify.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.component.AppStatusIconButton
import io.github.rabehx.securify.core.designsystem.component.ListItem
import io.github.rabehx.securify.core.designsystem.component.SegmentedList
import io.github.rabehx.securify.core.designsystem.component.StatusSeverity
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.feature.home.HomeUiState
import io.github.rabehx.securify.feature.home.IntegrityUiState

/** One row per security domain, followed by a row for Play Integrity. */
@Composable
fun DetectionList(
    uiState: HomeUiState,
    onScanDomain: (SecurityDomain) -> Unit,
    onCheckPlayIntegrity: () -> Unit,
    onShowDomainDetails: (SecurityDomain) -> Unit,
    onShowIntegrityDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedList(modifier = modifier) {
        SecurityDomain.entries.forEach { domain ->
            item { DomainItem(domain, uiState, onScanDomain, onShowDomainDetails) }
        }
        item { PlayIntegrityItem(uiState, onCheckPlayIntegrity, onShowIntegrityDetails) }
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
private fun PlayIntegrityItem(
    uiState: HomeUiState,
    onCheckPlayIntegrity: () -> Unit,
    onShowIntegrityDetails: () -> Unit,
) {
    val integrity = uiState.integrity
    val result = (integrity as? IntegrityUiState.Verified)?.verdict

    ListItem(
        title = R.string.play_integrity,
        subtitle = when {
            uiState.isIntegrityRunning -> stringResource(R.string.integrity_requesting)
            integrity is IntegrityUiState.Failed -> integrity.error.message()
            result == null -> stringResource(R.string.play_integrity_desc)
            result.meetsStrongIntegrity -> stringResource(R.string.integrity_strong)
            result.meetsDeviceIntegrity -> stringResource(R.string.integrity_device)
            result.meetsBasicIntegrity -> stringResource(R.string.integrity_basic)
            else -> stringResource(R.string.integrity_failed)
        },
        trailingContent = {
            AppStatusIconButton(
                severity = when {
                    integrity is IntegrityUiState.Failed -> StatusSeverity.Error
                    result == null -> StatusSeverity.Idle
                    result.meetsBasicIntegrity -> StatusSeverity.Success
                    else -> StatusSeverity.Error
                },
                onClick = onCheckPlayIntegrity,
                contentDescription = R.string.play_integrity,
                loading = uiState.isIntegrityRunning,
            )
        },
        onClick = { if (result != null) onShowIntegrityDetails() else onCheckPlayIntegrity() },
    )
}
