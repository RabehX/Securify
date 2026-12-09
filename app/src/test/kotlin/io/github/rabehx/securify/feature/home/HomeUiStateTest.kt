package io.github.rabehx.securify.feature.home

import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.FindingCategory
import io.github.rabehx.securify.core.model.HardwareAttestation
import io.github.rabehx.securify.core.model.HardwareRootTrust
import io.github.rabehx.securify.core.model.HardwareSecurityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThreatSeverity
import io.github.rabehx.securify.core.model.VerifiedBootState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HomeUiStateTest {

    private val cleanReports = SecurityDomain.entries.associateWith { ScanReport(threats = emptyList()) }

    @Test
    fun `initial state is Idle`() {
        assertEquals(DeviceOverviewStatus.Idle, HomeUiState().overviewStatus)
    }

    @Test
    fun `scanning takes precedence over threats and errors`() {
        val state = HomeUiState(
            domainReports = mapOf(SecurityDomain.Root to ScanReport(listOf(Threat("SU", "/system/bin/su")))),
            runningDomains = setOf(SecurityDomain.Injection),
            integrity = IntegrityUiState.Failed(IntegrityError.ServerNotConfigured),
        )

        assertEquals(DeviceOverviewStatus.Scanning, state.overviewStatus)
    }

    @Test
    fun `threats take precedence over verified integrity and errors`() {
        val state = HomeUiState(
            domainReports = mapOf(SecurityDomain.Root to ScanReport(listOf(Threat("SU", "/system/bin/su")))),
            integrity = IntegrityUiState.Verified(IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Strong))),
        )

        assertEquals(DeviceOverviewStatus.ThreatsDetected, state.overviewStatus)
    }

    @Test
    fun `policy and environment advisories do not trigger ThreatsDetected`() {
        val reportsWithPolicy = cleanReports + (
            SecurityDomain.Integrity to ScanReport(
                threats = emptyList(),
                advisories = listOf(
                    Threat(
                        code = "DEBUG_ENVIRONMENT_ACTIVE",
                        evidence = "adbd active",
                        severity = ThreatSeverity.Medium,
                        category = FindingCategory.Policy,
                    ),
                ),
            )
            )
        val state = HomeUiState(domainReports = reportsWithPolicy)

        assertFalse(state.hasThreats)
        assertEquals(DeviceOverviewStatus.DeviceProtected, state.overviewStatus)
    }

    @Test
    fun `failed integrity reports Error`() {
        val state = HomeUiState(
            domainReports = cleanReports,
            integrity = IntegrityUiState.Failed(IntegrityError.ServerNotConfigured),
        )

        assertEquals(DeviceOverviewStatus.Error, state.overviewStatus)
    }

    @Test
    fun `verified integrity maps Strong, Device, Basic, and empty levels`() {
        assertEquals(
            DeviceOverviewStatus.FullyProtected,
            HomeUiState(integrity = IntegrityUiState.Verified(IntegrityVerdict(setOf(DeviceIntegrityLevel.Strong)))).overviewStatus,
        )
        assertEquals(
            DeviceOverviewStatus.DeviceProtected,
            HomeUiState(integrity = IntegrityUiState.Verified(IntegrityVerdict(setOf(DeviceIntegrityLevel.Device)))).overviewStatus,
        )
        assertEquals(
            DeviceOverviewStatus.BasicProtection,
            HomeUiState(integrity = IntegrityUiState.Verified(IntegrityVerdict(setOf(DeviceIntegrityLevel.Basic)))).overviewStatus,
        )
        assertEquals(
            DeviceOverviewStatus.NotProtected,
            HomeUiState(integrity = IntegrityUiState.Verified(IntegrityVerdict(emptySet()))).overviewStatus,
        )
    }

    @Test
    fun `failed domain without integrity result reports Error`() {
        val state = HomeUiState(failedDomains = setOf(SecurityDomain.Emulator))

        assertEquals(DeviceOverviewStatus.Error, state.overviewStatus)
    }

    @Test
    fun `all clean domains without integrity result reports DeviceProtected`() {
        val state = HomeUiState(domainReports = cleanReports)

        assertEquals(DeviceOverviewStatus.DeviceProtected, state.overviewStatus)
    }

    @Test
    fun `partial clean domains without integrity result stays Idle`() {
        val state = HomeUiState(domainReports = mapOf(SecurityDomain.Root to ScanReport(emptyList())))

        assertEquals(DeviceOverviewStatus.Idle, state.overviewStatus)
    }

    @Test
    fun `hardware attestation elevates FOSS clean scan and flags unlocked or unverified hardware`() {
        val verifiedHardware = HardwareAttestation(
            isVerified = true,
            attestationSecurityLevel = HardwareSecurityLevel.StrongBox,
            keyMintSecurityLevel = HardwareSecurityLevel.StrongBox,
            bootloaderLocked = true,
            verifiedBootState = VerifiedBootState.Verified,
            rootOfTrustHardwareEnforced = true,
            challengeVerified = true,
            chainVerified = true,
            rootTrust = HardwareRootTrust.GoogleHardwareEc2026,
            certificateActive = true,
            proofOfPossessionVerified = true,
        )
        assertEquals(
            DeviceOverviewStatus.FullyProtected,
            HomeUiState(
                domainReports = cleanReports,
                hardwareAttestation = HardwareAttestationUiState.Verified(verifiedHardware),
            ).overviewStatus,
        )

        val selfSignedGraphene = verifiedHardware.copy(verifiedBootState = VerifiedBootState.SelfSigned)
        assertEquals(
            DeviceOverviewStatus.DeviceProtected,
            HomeUiState(
                domainReports = cleanReports,
                hardwareAttestation = HardwareAttestationUiState.Verified(selfSignedGraphene),
            ).overviewStatus,
        )

        val unlockedBoot = verifiedHardware.copy(
            isVerified = false,
            bootloaderLocked = false,
            verifiedBootState = VerifiedBootState.Unverified,
        )
        assertEquals(
            DeviceOverviewStatus.NotProtected,
            HomeUiState(
                domainReports = cleanReports,
                hardwareAttestation = HardwareAttestationUiState.Verified(unlockedBoot),
            ).overviewStatus,
        )

        val failedVerification = verifiedHardware.copy(isVerified = false)
        assertEquals(
            DeviceOverviewStatus.NotProtected,
            HomeUiState(
                domainReports = cleanReports,
                hardwareAttestation = HardwareAttestationUiState.Verified(failedVerification),
            ).overviewStatus,
        )
    }
}
