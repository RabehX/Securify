package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.rei.model.ScanStatus
import io.github.rabehx.rei.model.SecurityReport
import io.github.rabehx.rei.model.Severity
import io.github.rabehx.rei.model.ThreatCode
import io.github.rabehx.rei.model.ThreatFinding
import io.github.rabehx.securify.core.model.Threat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ReiSecurityScanRepositoryTest {

    @Test
    fun `maps successful findings and normalizes blank evidence to null`() {
        val report = SecurityReport(
            findings = listOf(
                ThreatFinding(code = ThreatCode.SU_BINARY_FOUND, severity = Severity.HIGH, evidence = "/system/bin/su"),
                ThreatFinding(code = ThreatCode.KERNEL_SU_DETECTED, severity = Severity.CRITICAL, evidence = "   "),
            ),
            status = ScanStatus.SUCCESS,
        )

        val mapped = report.asExternalModel()

        assertEquals(
            listOf(
                Threat(code = "SU_BINARY_FOUND", evidence = "/system/bin/su"),
                Threat(code = "KERNEL_SU_DETECTED", evidence = null),
            ),
            mapped.threats,
        )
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
}
