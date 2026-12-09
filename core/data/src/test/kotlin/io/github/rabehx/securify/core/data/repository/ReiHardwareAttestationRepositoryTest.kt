package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.rei.model.AttestationProvisioningMethod
import io.github.rabehx.rei.model.AttestationRevocationResult
import io.github.rabehx.rei.model.AttestationRootOfTrust
import io.github.rabehx.rei.model.AttestationRootTrust
import io.github.rabehx.rei.model.AttestationSecurityLevel
import io.github.rabehx.rei.model.AttestationStatus
import io.github.rabehx.rei.model.CompanionAlgorithmStatus
import io.github.rabehx.rei.model.HardwareAttestationReport
import io.github.rabehx.rei.model.ProofOfPossession
import io.github.rabehx.rei.model.RevocationReason
import io.github.rabehx.rei.model.RevocationStatus
import io.github.rabehx.rei.model.Severity
import io.github.rabehx.rei.model.StrongBoxAttestationSummary
import io.github.rabehx.rei.model.StrongBoxProbeStatus
import io.github.rabehx.rei.model.ThreatCode
import io.github.rabehx.rei.model.ThreatFinding
import io.github.rabehx.rei.model.VerifiedBootState as ReiVerifiedBootState
import io.github.rabehx.securify.core.data.model.HardwareAttestationError
import io.github.rabehx.securify.core.data.model.HardwareAttestationResult
import io.github.rabehx.securify.core.model.HardwareProvisioningMethod
import io.github.rabehx.securify.core.model.HardwareRootTrust
import io.github.rabehx.securify.core.model.HardwareSecurityLevel
import io.github.rabehx.securify.core.model.VerifiedBootState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReiHardwareAttestationRepositoryTest {

    private fun verifiedStrongBoxReport(): HardwareAttestationReport = HardwareAttestationReport(
        status = AttestationStatus.VERIFIED,
        attestationSecurityLevel = AttestationSecurityLevel.STRONGBOX,
        keyMintSecurityLevel = AttestationSecurityLevel.STRONGBOX,
        attestationVersion = 400,
        keyMintVersion = 400,
        provisioningMethod = AttestationProvisioningMethod.REMOTELY_PROVISIONED,
        rootTrust = AttestationRootTrust.GOOGLE_HARDWARE_EC_2026,
        rootSpkiSha256 = "3ee44512a1af2beb39c889490c60ea3f82e43f5d5a5532f5ab9419f676cd07ec",
        challengeVerified = true,
        chainVerified = true,
        leafPublicKeyVerified = true,
        rootOfTrust = AttestationRootOfTrust(
            deviceLocked = true,
            verifiedBootState = ReiVerifiedBootState.VERIFIED,
            rawVerifiedBootState = 0,
            verifiedBootKeySha256 = "aa".repeat(32),
            verifiedBootHash = "8f2d4e19a3b7c051e6d824f1a9c03b7e45d1f82a60b9c3e714a8d2f5b06e9c12",
        ),
        osVersion = 170000,
        osPatchLevel = 202611,
        vendorPatchLevel = 20261105,
        bootPatchLevel = 20261105,
        moduleHashSha256 = "11".repeat(32),
        revocation = AttestationRevocationResult(status = RevocationStatus.ACTIVE),
        proofOfPossession = ProofOfPossession(
            verified = true,
            algorithm = "SHA256withECDSA",
            payloadBase64 = "cGF5bG9hZA==",
            signatureBase64 = "c2ln",
        ),
        strongBox = StrongBoxAttestationSummary(status = StrongBoxProbeStatus.VERIFIED, featureDeclared = true),
        companionAlgorithmStatus = CompanionAlgorithmStatus.AGREED,
    )

    @Test
    fun `maps verified StrongBox RKP Google EC 2026 attestation directly from Rei report`() {
        val result = verifiedStrongBoxReport().asExternalResult() as HardwareAttestationResult.Success
        val att = result.attestation

        assertTrue(att.isVerified)
        assertEquals(HardwareSecurityLevel.StrongBox, att.attestationSecurityLevel)
        assertEquals(HardwareSecurityLevel.StrongBox, att.keyMintSecurityLevel)
        assertEquals("KeyMint 4.0", att.halGeneration)
        assertEquals(HardwareProvisioningMethod.RemotelyProvisioned, att.provisioningMethod)
        assertEquals(HardwareRootTrust.GoogleHardwareEc2026, att.rootTrust)
        assertEquals(true, att.certificateActive)
        assertEquals(true, att.proofOfPossessionVerified)
        assertEquals(true, att.strongBoxCrossCheckPassed)
        assertTrue(att.antiSpoofingPassed)
        assertEquals(VerifiedBootState.Verified, att.verifiedBootState)
        assertEquals(true, att.bootloaderLocked)
        assertEquals("2026-11", att.osPatchLevel)
        assertEquals("2026-11-05", att.vendorPatchLevel)
        assertEquals("2026-11-05", att.bootPatchLevel)
        assertEquals("11".repeat(32), att.moduleHashSha256)
        assertTrue(att.rootCertificateSha256!!.startsWith("3E:E4:45:12:"))
        assertTrue(att.meetsDeviceHardwareIntegrity)
        assertTrue(att.meetsStrongHardwareIntegrity)
    }

    @Test
    fun `locked SelfSigned custom AVB satisfies device integrity but not strong`() {
        val report = verifiedStrongBoxReport().copy(
            rootTrust = AttestationRootTrust.GOOGLE_HARDWARE_RSA,
            rootOfTrust = verifiedStrongBoxReport().rootOfTrust!!.copy(
                verifiedBootState = ReiVerifiedBootState.SELF_SIGNED,
                rawVerifiedBootState = 1,
            ),
        )

        val att = (report.asExternalResult() as HardwareAttestationResult.Success).attestation

        assertTrue(att.meetsDeviceHardwareIntegrity)
        assertFalse(att.meetsStrongHardwareIntegrity)
    }

    @Test
    fun `failed Rei status propagates to meetsDeviceHardwareIntegrity and individual check rows`() {
        val base = verifiedStrongBoxReport()

        val revoked = base.copy(
            status = AttestationStatus.FAILED,
            revocation = AttestationRevocationResult(
                status = RevocationStatus.REVOKED,
                reason = RevocationReason.KEY_COMPROMISE,
            ),
        ).asExternalModel()
        assertEquals(false, revoked.certificateActive)
        assertFalse(revoked.meetsDeviceHardwareIntegrity)

        val sbContradiction = base.copy(
            status = AttestationStatus.FAILED,
            strongBox = StrongBoxAttestationSummary(status = StrongBoxProbeStatus.CONTRADICTION_DETECTED),
        ).asExternalModel()
        assertEquals(false, sbContradiction.strongBoxCrossCheckPassed)
        assertFalse(sbContradiction.antiSpoofingPassed)
        assertFalse(sbContradiction.meetsDeviceHardwareIntegrity)

        val companionSplit = base.copy(
            status = AttestationStatus.FAILED,
            companionAlgorithmStatus = CompanionAlgorithmStatus.AOSP_SOFTWARE_SPLIT,
        ).asExternalModel()
        assertFalse(companionSplit.antiSpoofingPassed)
        assertFalse(companionSplit.meetsDeviceHardwareIntegrity)

        val trickyStore = base.copy(
            status = AttestationStatus.FAILED,
            findings = listOf(
                ThreatFinding(
                    code = ThreatCode.TRICKY_STORE_ARTIFACT_DETECTED,
                    severity = Severity.CRITICAL,
                    evidence = "Decoy key contained attestation extension",
                ),
            ),
        ).asExternalModel()
        assertFalse(trickyStore.antiSpoofingPassed)
        assertFalse(trickyStore.meetsDeviceHardwareIntegrity)
    }

    @Test
    fun `maps UNAVAILABLE status to Unsupported failure`() {
        val report = HardwareAttestationReport(
            status = AttestationStatus.UNAVAILABLE,
            diagnosticMessage = "KeyStore error -74: keys not provisioned",
        )

        assertEquals(
            HardwareAttestationResult.Failure(HardwareAttestationError.Unsupported),
            report.asExternalResult(),
        )
    }
}
