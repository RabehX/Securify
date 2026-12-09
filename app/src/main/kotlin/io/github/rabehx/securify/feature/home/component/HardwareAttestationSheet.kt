package io.github.rabehx.securify.feature.home.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.AlertTriangle
import io.github.lyxnx.compose.ui.tablericons.outline.Check
import io.github.lyxnx.compose.ui.tablericons.outline.Cpu
import io.github.lyxnx.compose.ui.tablericons.outline.ShieldCheck
import io.github.lyxnx.compose.ui.tablericons.outline.ShieldLock
import io.github.lyxnx.compose.ui.tablericons.outline.X
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.data.model.HardwareAttestationError
import io.github.rabehx.securify.core.designsystem.component.BottomSheet
import io.github.rabehx.securify.core.designsystem.theme.codeSmall
import io.github.rabehx.securify.core.model.HardwareAttestation
import io.github.rabehx.securify.core.model.HardwareProvisioningMethod
import io.github.rabehx.securify.core.model.HardwareRootTrust
import io.github.rabehx.securify.core.model.HardwareSecurityLevel
import io.github.rabehx.securify.core.model.VerifiedBootState

@Composable
fun HardwareAttestationSheet(
    attestation: HardwareAttestation,
    onDismissRequest: () -> Unit,
) {
    BottomSheet(title = R.string.hardware_attestation, onDismissRequest = onDismissRequest) {
        HardwareAttestationContent(attestation = attestation)
    }
}

@Composable
internal fun HardwareAttestationError.message(): String = when (this) {
    HardwareAttestationError.Unsupported -> stringResource(R.string.hardware_error_unsupported)
    is HardwareAttestationError.KeyStoreFailure -> stringResource(R.string.hardware_error_keystore, details)
}

@Composable
internal fun HardwareAttestationContent(
    attestation: HardwareAttestation,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SecurityLevelCard(attestation)
        VerifiedBootCard(attestation)
        CryptographicChecksCard(attestation)
        PatchAndDigestCard(attestation)
    }
}

@Composable
private fun SecurityLevelCard(attestation: HardwareAttestation) {
    val level = minOf(attestation.attestationSecurityLevel, attestation.keyMintSecurityLevel)
    val tone = when (level) {
        HardwareSecurityLevel.StrongBox, HardwareSecurityLevel.TrustedEnvironment -> VerdictTone.Good
        HardwareSecurityLevel.Software -> VerdictTone.Bad
    }
    val subtitleRes = when (level) {
        HardwareSecurityLevel.StrongBox -> R.string.hardware_level_strongbox
        HardwareSecurityLevel.TrustedEnvironment -> R.string.hardware_level_tee
        HardwareSecurityLevel.Software -> R.string.hardware_level_software
    }
    val provisioningLabel = when (attestation.provisioningMethod) {
        HardwareProvisioningMethod.RemotelyProvisioned -> stringResource(R.string.attestation_provisioning_rkp)
        HardwareProvisioningMethod.FactoryProvisioned -> stringResource(R.string.attestation_provisioning_factory)
        HardwareProvisioningMethod.Software -> stringResource(R.string.attestation_provisioning_software)
        HardwareProvisioningMethod.Unknown -> null
    }
    val metadataLine = listOfNotNull(attestation.halGeneration, provisioningLabel)
        .joinToString(" · ")
        .takeIf { it.isNotEmpty() }

    val colors = MaterialTheme.colorScheme
    val contentColor = if (tone == VerdictTone.Good) colors.onPrimaryContainer else colors.onErrorContainer

    VerdictSurface(tone) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
            Icon(
                imageVector = if (tone == VerdictTone.Good) TablerIcons.Outline.Cpu else TablerIcons.Outline.AlertTriangle,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.hardware_security_level_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                )
                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f),
                )
                if (metadataLine != null) {
                    Text(
                        text = metadataLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.72f),
                    )
                }
            }
        }
    }
}

@Composable
private fun VerifiedBootCard(attestation: HardwareAttestation) {
    val locked = attestation.bootloaderLocked == true
    val bootState = attestation.verifiedBootState
    val tone = when {
        locked && bootState == VerifiedBootState.Verified && attestation.rootOfTrustHardwareEnforced -> VerdictTone.Good
        locked && bootState == VerifiedBootState.SelfSigned && attestation.rootOfTrustHardwareEnforced -> VerdictTone.Warning
        bootState == null && attestation.bootloaderLocked == null -> VerdictTone.Neutral
        else -> VerdictTone.Bad
    }
    val colors = MaterialTheme.colorScheme
    val contentColor = when (tone) {
        VerdictTone.Good -> colors.onPrimaryContainer
        VerdictTone.Warning -> colors.onSecondaryContainer
        VerdictTone.Bad -> colors.onErrorContainer
        VerdictTone.Neutral -> colors.onSurface
    }
    val bootLabel = when (bootState) {
        VerifiedBootState.Verified -> stringResource(R.string.boot_state_verified)
        VerifiedBootState.SelfSigned -> stringResource(R.string.boot_state_self_signed)
        VerifiedBootState.Unverified -> stringResource(R.string.boot_state_unverified)
        VerifiedBootState.Failed -> stringResource(R.string.boot_state_failed)
        null -> stringResource(R.string.unknown)
    }
    val lockLabel = when (attestation.bootloaderLocked) {
        true -> stringResource(R.string.bootloader_locked)
        false -> stringResource(R.string.bootloader_unlocked)
        null -> stringResource(R.string.unknown)
    }

    VerdictSurface(tone) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
            Icon(
                imageVector = when (tone) {
                    VerdictTone.Good -> TablerIcons.Outline.ShieldCheck
                    VerdictTone.Warning, VerdictTone.Neutral -> TablerIcons.Outline.ShieldLock
                    VerdictTone.Bad -> TablerIcons.Outline.AlertTriangle
                },
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.verified_boot_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                )
                Text(
                    text = "$lockLabel · $bootLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun CryptographicChecksCard(attestation: HardwareAttestation) {
    val rootLabel = when (attestation.rootTrust) {
        HardwareRootTrust.GoogleHardwareRsa -> stringResource(R.string.attestation_root_google_rsa)
        HardwareRootTrust.GoogleHardwareEc2026 -> stringResource(R.string.attestation_root_google_ec)
        HardwareRootTrust.AospSoftware -> stringResource(R.string.attestation_root_aosp_software)
        HardwareRootTrust.SamsungKnox -> stringResource(R.string.attestation_root_samsung_knox)
        HardwareRootTrust.CallerTrusted -> stringResource(R.string.attestation_root_custom)
        HardwareRootTrust.OemOrUnknown, HardwareRootTrust.Unverified -> stringResource(R.string.attestation_root_untrusted)
    }

    VerdictSurface(VerdictTone.Neutral) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(R.string.attestation_checks_title)
            AttestationCheckRow(
                title = stringResource(R.string.attestation_challenge_verified),
                passed = attestation.challengeVerified,
            )
            AttestationCheckRow(
                title = stringResource(R.string.attestation_chain_verified),
                passed = attestation.chainVerified,
            )
            AttestationCheckRow(
                title = rootLabel,
                passed = attestation.rootTrust.isTrustedHardware,
            )
            AttestationCheckRow(
                title = stringResource(R.string.attestation_hardware_root_enforced),
                passed = attestation.rootOfTrustHardwareEnforced && attestation.isHardwareBacked,
            )
            attestation.proofOfPossessionVerified?.let { popPassed ->
                AttestationCheckRow(
                    title = stringResource(R.string.attestation_pop_verified),
                    passed = popPassed,
                )
            }
            attestation.certificateActive?.let { active ->
                AttestationCheckRow(
                    title = stringResource(R.string.attestation_not_revoked),
                    passed = active,
                )
            }
            attestation.strongBoxCrossCheckPassed?.let { crossCheckPassed ->
                AttestationCheckRow(
                    title = stringResource(R.string.attestation_strongbox_crosscheck),
                    passed = crossCheckPassed,
                )
            }
            AttestationCheckRow(
                title = stringResource(R.string.attestation_anti_spoofing),
                passed = attestation.antiSpoofingPassed,
            )
        }
    }
}

@Composable
private fun PatchAndDigestCard(attestation: HardwareAttestation) {
    val osPatch = attestation.osPatchLevel
    val vendorPatch = attestation.vendorPatchLevel
    val bootPatch = attestation.bootPatchLevel
    if (osPatch == null &&
        vendorPatch == null &&
        bootPatch == null &&
        attestation.verifiedBootHash == null &&
        attestation.moduleHashSha256 == null &&
        attestation.rootCertificateSha256 == null
    ) {
        return
    }
    val colors = MaterialTheme.colorScheme
    VerdictSurface(VerdictTone.Neutral) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (osPatch != null || vendorPatch != null || bootPatch != null) {
                SectionLabel(R.string.attestation_patch_levels_title)
                osPatch?.let {
                    Text(
                        text = stringResource(R.string.attestation_os_patch, it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
                vendorPatch?.let {
                    Text(
                        text = stringResource(R.string.attestation_vendor_patch, it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
                bootPatch?.let {
                    Text(
                        text = stringResource(R.string.attestation_boot_patch, it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }
            attestation.verifiedBootHash?.let { hash ->
                Spacer(Modifier.height(4.dp))
                SectionLabel(R.string.attestation_vbmeta_digest)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = hash,
                        style = MaterialTheme.typography.codeSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            attestation.moduleHashSha256?.let { moduleHash ->
                Spacer(Modifier.height(4.dp))
                SectionLabel(R.string.attestation_module_hash)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = moduleHash,
                        style = MaterialTheme.typography.codeSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            attestation.rootCertificateSha256?.let { rootSha ->
                Spacer(Modifier.height(4.dp))
                SectionLabel(R.string.attestation_root_sha256)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = rootSha,
                        style = MaterialTheme.typography.codeSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(@StringRes label: Int) {
    Text(
        text = stringResource(label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun AttestationCheckRow(
    title: String,
    passed: Boolean,
) {
    val verdictState = stringResource(
        if (passed) R.string.integrity_verdict_passed else R.string.integrity_verdict_not_met,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { stateDescription = verdictState },
    ) {
        Icon(
            imageVector = if (passed) TablerIcons.Outline.Check else TablerIcons.Outline.X,
            contentDescription = null,
            tint = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (passed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
