package io.github.rabehx.securify.feature.home

import io.github.rabehx.securify.core.model.FindingCategory
import io.github.rabehx.securify.core.model.HardwareAttestation
import io.github.rabehx.securify.core.model.HardwareProvisioningMethod
import io.github.rabehx.securify.core.model.HardwareRootTrust
import io.github.rabehx.securify.core.model.HardwareSecurityLevel
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThreatSeverity
import io.github.rabehx.securify.core.model.VerifiedBootState
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanReportFormatterTest {

    @Test
    fun `formats clean, threat, advisory, and hardware attestation findings into markdown`() {
        val state = HomeUiState(
            domainReports = mapOf(
                SecurityDomain.Root to ScanReport(
                    listOf(Threat("KERNEL_SU_DETECTED", "ksu active", ThreatSeverity.Critical)),
                ),
                SecurityDomain.Injection to ScanReport(emptyList()),
                SecurityDomain.Integrity to ScanReport(
                    threats = emptyList(),
                    advisories = listOf(
                        Threat("DEBUG_ENVIRONMENT_ACTIVE", "adbd active", ThreatSeverity.Medium, FindingCategory.Policy),
                    ),
                ),
            ),
            hardwareAttestation = HardwareAttestationUiState.Verified(
                HardwareAttestation(
                    isVerified = false,
                    attestationSecurityLevel = HardwareSecurityLevel.TrustedEnvironment,
                    keyMintSecurityLevel = HardwareSecurityLevel.TrustedEnvironment,
                    bootloaderLocked = false,
                    verifiedBootState = VerifiedBootState.Unverified,
                    rootOfTrustHardwareEnforced = true,
                    challengeVerified = true,
                    chainVerified = true,
                    rootTrust = HardwareRootTrust.GoogleHardwareEc2026,
                    provisioningMethod = HardwareProvisioningMethod.RemotelyProvisioned,
                    halGeneration = "KeyMint 4.0",
                    certificateActive = true,
                    proofOfPossessionVerified = true,
                    osPatchLevel = "2026-11",
                ),
            ),
        )

        val markdown = formatScanReportMarkdown(
            uiState = state,
            versionName = "2.1.0-foss",
            isPlayFlavor = false,
        )

        assertTrue(markdown.contains("# Securify Security Audit"))
        assertTrue(markdown.contains("2.1.0-foss (foss)"))
        assertTrue(markdown.contains("`KERNEL_SU_DETECTED` — `ksu active`"))
        assertTrue(markdown.contains("- **Injection:** CLEAN"))
        assertTrue(markdown.contains("- **Integrity:** CLEAN"))
        assertTrue(markdown.contains("[Policy / Medium] `DEBUG_ENVIRONMENT_ACTIVE` — `adbd active`"))
        assertTrue(markdown.contains("## Hardware Key Attestation"))
        assertTrue(markdown.contains("- **HAL Generation:** KeyMint 4.0"))
        assertTrue(markdown.contains("- **Provisioning:** RemotelyProvisioned"))
        assertTrue(markdown.contains("- **Root Trust:** GoogleHardwareEc2026"))
        assertTrue(markdown.contains("- **Proof of Possession:** true"))
        assertTrue(markdown.contains("- **Certificate Active (CRL):** true"))
        assertTrue(markdown.contains("- **OS Patch Level:** 2026-11"))
    }
}
