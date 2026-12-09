package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.rei.model.AttestationRootOfTrust
import io.github.rabehx.rei.model.AttestationRootTrust
import io.github.rabehx.rei.model.AttestationSecurityLevel
import io.github.rabehx.rei.model.AttestationStatus
import io.github.rabehx.rei.model.Confidence
import io.github.rabehx.rei.model.FindingKind
import io.github.rabehx.rei.model.HardwareAttestationReport
import io.github.rabehx.rei.model.ScanDomain
import io.github.rabehx.rei.model.ScanStatus
import io.github.rabehx.rei.model.SecurityReport
import io.github.rabehx.rei.model.Severity
import io.github.rabehx.rei.model.ThreatCode
import io.github.rabehx.rei.model.ThreatFinding
import io.github.rabehx.rei.model.VerifiedBootState as ReiVerifiedBootState
import io.github.rabehx.securify.core.data.model.HardwareAttestationResult
import io.github.rabehx.securify.core.model.FindingCategory
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThreatSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ReiSecurityScanRepositoryTest {

    @Test
    fun `maps clean report to empty threats and advisories`() {
        val mapped = SecurityReport(findings = emptyList(), status = ScanStatus.SUCCESS).asExternalModel()

        assertTrue(mapped.threats.isEmpty())
        assertTrue(mapped.advisories.isEmpty())
    }

    @Test
    fun `separates active tamper threats from policy notices and normalizes blank evidence`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(code = ThreatCode.SU_BINARY_FOUND, severity = Severity.HIGH, evidence = "/system/bin/su"),
                ThreatFinding(code = ThreatCode.KERNEL_SU_DETECTED, severity = Severity.CRITICAL, evidence = "   "),
                ThreatFinding(code = ThreatCode.DEBUG_ENVIRONMENT_ACTIVE, severity = Severity.MEDIUM, evidence = "adbd active"),
            ),
            status = ScanStatus.SUCCESS,
        )

        val mapped = report.asExternalModel()

        assertEquals(
            listOf(
                Threat(code = "KERNEL_SU_DETECTED", evidence = null, severity = ThreatSeverity.Critical),
                Threat(code = "SU_BINARY_FOUND", evidence = "/system/bin/su", severity = ThreatSeverity.High),
            ),
            mapped.threats,
        )
        assertEquals(
            listOf(
                Threat(
                    code = "DEBUG_ENVIRONMENT_ACTIVE",
                    evidence = "adbd active",
                    severity = ThreatSeverity.Medium,
                    category = FindingCategory.Policy,
                ),
            ),
            mapped.advisories,
        )
    }

    @Test
    fun `policy, environment, and uncorroborated weak findings never trigger active threats`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(
                    code = ThreatCode.DEBUG_ENVIRONMENT_ACTIVE,
                    severity = Severity.MEDIUM,
                    evidence = "adbd active",
                    kind = FindingKind.POLICY,
                ),
                ThreatFinding(
                    code = ThreatCode.VIRTUAL_GPU_RENDERER_DETECTED,
                    severity = Severity.LOW,
                    evidence = "Virtualized GPU [ChromeOS ARC]",
                    kind = FindingKind.ENVIRONMENT,
                    confidence = Confidence.WEAK_HEURISTIC,
                ),
                ThreatFinding(
                    code = ThreatCode.EXECUTABLE_ANON_MEMORY,
                    severity = Severity.MEDIUM,
                    evidence = "single rwx page",
                    kind = FindingKind.TAMPER,
                    confidence = Confidence.WEAK_HEURISTIC,
                ),
                ThreatFinding(
                    code = ThreatCode.INSECURE_BOOT_STATE,
                    severity = Severity.LOW,
                    evidence = "shadow telemetry",
                    kind = FindingKind.SHADOW,
                ),
            ),
            status = ScanStatus.SUCCESS,
        )

        val mapped = report.asExternalModel()

        assertTrue(mapped.threats.isEmpty())
        assertEquals(3, mapped.advisories.size)
        assertTrue(mapped.advisories.none { it.evidence == "shadow telemetry" })
        assertEquals(FindingCategory.Policy, mapped.advisories.first { it.code == "DEBUG_ENVIRONMENT_ACTIVE" }.category)
        assertEquals(FindingCategory.Environment, mapped.advisories.first { it.code == "VIRTUAL_GPU_RENDERER_DETECTED" }.category)
    }

    @Test
    fun `throws when indeterminate report has no findings`() {
        val statuses = listOf(
            ScanStatus.UNAVAILABLE,
            ScanStatus.PROTOCOL_ERROR,
            ScanStatus.INTERNAL_ERROR,
        )

        statuses.forEach { status ->
            val report = SecurityReport(
                findings = emptyList(),
                status = status,
                errorMessage = "failure: $status",
            )
            assertThrows(IllegalStateException::class.java) {
                report.asExternalModel()
            }
        }
    }

    @Test
    fun `throws when diagnostic unknown finding makes report indeterminate`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(
                    code = ThreatCode.UNKNOWN,
                    severity = Severity.LOW,
                    evidence = "/proc/self/maps open failed: errno=13",
                ),
            ),
            status = ScanStatus.SUCCESS,
        )

        val error = assertThrows(IllegalStateException::class.java) {
            report.asExternalModel()
        }
        assertEquals("/proc/self/maps open failed: errno=13", error.message)
    }

    @Test
    fun `surfaces detected threats even when status is indeterminate`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(code = ThreatCode.FRIDA_ARTIFACT_FOUND, severity = Severity.HIGH, evidence = "frida-agent.so"),
            ),
            status = ScanStatus.PROTOCOL_ERROR,
            errorMessage = "partial payload error",
        )

        val mapped = report.asExternalModel()

        assertEquals(
            listOf(Threat(code = "FRIDA_ARTIFACT_FOUND", evidence = "frida-agent.so")),
            mapped.threats,
        )
    }

    @Test
    fun `filters diagnostic unknown finding when real threats are also present`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(code = ThreatCode.SU_BINARY_FOUND, severity = Severity.CRITICAL, evidence = "/system/bin/su"),
                ThreatFinding(code = ThreatCode.UNKNOWN, severity = Severity.LOW, evidence = "probe failed"),
            ),
            status = ScanStatus.SUCCESS,
        )

        val mapped = report.asExternalModel()

        assertEquals(
            listOf(Threat(code = "SU_BINARY_FOUND", evidence = "/system/bin/su", severity = ThreatSeverity.Critical)),
            mapped.threats,
        )
    }

    @Test
    fun `splits single-pass report by domain preserving domain-scoped failures and embedded attestation`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(code = ThreatCode.ROOT_ARTIFACT_FOUND, severity = Severity.CRITICAL, evidence = "/dev/df, /dev/dflog"),
                ThreatFinding(code = ThreatCode.ZYGOTE_INJECTED, severity = Severity.CRITICAL, evidence = "zygisk"),
                ThreatFinding(
                    code = ThreatCode.UNKNOWN,
                    severity = Severity.LOW,
                    evidence = "/proc/self/maps denied",
                    originDomain = ScanDomain.INJECTION,
                ),
            ),
            status = ScanStatus.SUCCESS,
            hardwareAttestation = HardwareAttestationReport(
                status = AttestationStatus.VERIFIED,
                attestationSecurityLevel = AttestationSecurityLevel.STRONGBOX,
                keyMintSecurityLevel = AttestationSecurityLevel.STRONGBOX,
                rootTrust = AttestationRootTrust.GOOGLE_HARDWARE_EC_2026,
                challengeVerified = true,
                chainVerified = true,
                rootOfTrust = AttestationRootOfTrust(
                    deviceLocked = true,
                    verifiedBootState = ReiVerifiedBootState.VERIFIED,
                    rawVerifiedBootState = 0,
                    verifiedBootKeySha256 = null,
                    verifiedBootHash = null,
                ),
            ),
        )

        val deviceScan = report.asExternalDeviceScan()
        val byDomain = deviceScan.domainReports

        assertEquals(
            listOf(Threat(code = "ROOT_ARTIFACT_FOUND", evidence = "/dev/df, /dev/dflog", severity = ThreatSeverity.Critical)),
            byDomain.getValue(SecurityDomain.Root).getOrThrow().threats,
        )
        assertEquals(
            listOf(Threat(code = "ZYGOTE_INJECTED", evidence = "zygisk", severity = ThreatSeverity.Critical)),
            byDomain.getValue(SecurityDomain.Framework).getOrThrow().threats,
        )
        assertTrue(byDomain.getValue(SecurityDomain.Injection).isFailure)
        assertEquals("/proc/self/maps denied", byDomain.getValue(SecurityDomain.Injection).exceptionOrNull()?.message)
        assertTrue(byDomain.getValue(SecurityDomain.Emulator).getOrThrow().threats.isEmpty())
        assertTrue(byDomain.getValue(SecurityDomain.Integrity).getOrThrow().threats.isEmpty())
        val hka = deviceScan.hardwareAttestation as HardwareAttestationResult.Success
        assertTrue(hka.attestation.meetsStrongHardwareIntegrity)
    }

    @Test
    fun `elevates cross-domain corroborated tamper signals into threats`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(
                    code = ThreatCode.VFS_MOUNT_INCONSISTENCY,
                    severity = Severity.HIGH,
                    evidence = "mount drift",
                    kind = FindingKind.TAMPER,
                    confidence = Confidence.STRONG_HEURISTIC,
                ),
                ThreatFinding(
                    code = ThreatCode.SYSTEM_CODE_COW_DETECTED,
                    severity = Severity.HIGH,
                    evidence = "dirty libc page",
                    kind = FindingKind.TAMPER,
                    confidence = Confidence.STRONG_HEURISTIC,
                ),
            ),
            status = ScanStatus.SUCCESS,
        )

        val byDomain = report.asExternalDeviceScan().domainReports

        assertEquals(
            listOf(Threat(code = "VFS_MOUNT_INCONSISTENCY", evidence = "mount drift", severity = ThreatSeverity.High)),
            byDomain.getValue(SecurityDomain.Root).getOrThrow().threats,
        )
        assertEquals(
            listOf(Threat(code = "SYSTEM_CODE_COW_DETECTED", evidence = "dirty libc page", severity = ThreatSeverity.High)),
            byDomain.getValue(SecurityDomain.Injection).getOrThrow().threats,
        )
        assertTrue(byDomain.getValue(SecurityDomain.Framework).getOrThrow().threats.isEmpty())
    }

    @Test
    fun `maps every security domain to its corresponding Rei scan domain`() {
        assertEquals(
            ScanDomain.entries.toSet(),
            SecurityDomain.entries.map(SecurityDomain::toReiDomain).toSet(),
        )
    }

    @Test
    fun `every non-diagnostic Rei 2_1_0 threat code belongs to a mapped scan domain`() {
        val activeCodes = ThreatCode.entries.filter { it != ThreatCode.UNKNOWN }
        assertEquals(58, activeCodes.size)
        val reiDomains = SecurityDomain.entries.map(SecurityDomain::toReiDomain).toSet()
        for (code in activeCodes) {
            assertTrue("Unmapped domain for $code", code.domain in reiDomains)
        }
    }
}
