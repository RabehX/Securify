package io.github.rabehx.securify.feature.home

import io.github.rabehx.securify.core.model.HardwareProvisioningMethod
import io.github.rabehx.securify.core.model.SecurityDomain

/** Formats [HomeUiState] as a Markdown report without device serials or personal identifiers. */
internal fun formatScanReportMarkdown(
    uiState: HomeUiState,
    versionName: String,
    isPlayFlavor: Boolean,
): String = buildString {
    val edition = if (isPlayFlavor) "play" else "foss"
    appendLine("# Securify Security Audit")
    appendLine("- **Version:** $versionName ($edition)")
    appendLine("- **Overview Verdict:** ${uiState.overviewStatus.name}")
    appendLine()

    appendLine("## On-Device Domains")
    for (domain in SecurityDomain.entries) {
        val status = when {
            domain in uiState.failedDomains -> "FAILED"
            domain !in uiState.domainReports -> "NOT_RUN"
            else -> {
                val threats = uiState.domainReports.getValue(domain).threats
                if (threats.isEmpty()) "CLEAN" else "THREATS (${threats.size})"
            }
        }
        appendLine("- **${domain.name}:** $status")
        val report = uiState.domainReports[domain]
        report?.threats?.forEach { threat ->
            val detail = threat.evidence?.let { " — `$it`" }.orEmpty()
            appendLine("  - [${threat.severity.name}] `${threat.code}`$detail")
        }
        report?.advisories?.forEach { advisory ->
            val detail = advisory.evidence?.let { " — `$it`" }.orEmpty()
            appendLine("  - [${advisory.category.name} / ${advisory.severity.name}] `${advisory.code}`$detail")
        }
    }

    when (val hw = uiState.hardwareAttestation) {
        HardwareAttestationUiState.Idle, HardwareAttestationUiState.Loading -> Unit
        is HardwareAttestationUiState.Failed -> {
            appendLine()
            appendLine("## Hardware Key Attestation")
            appendLine("- **Status:** FAILED (${hw.error::class.simpleName})")
        }
        is HardwareAttestationUiState.Verified -> {
            val att = hw.attestation
            appendLine()
            appendLine("## Hardware Key Attestation")
            appendLine("- **Security Level:** ${att.attestationSecurityLevel.name} (KeyMint: ${att.keyMintSecurityLevel.name})")
            att.halGeneration?.let { appendLine("- **HAL Generation:** $it") }
            if (att.provisioningMethod != HardwareProvisioningMethod.Unknown) {
                appendLine("- **Provisioning:** ${att.provisioningMethod.name}")
            }
            appendLine("- **Root Trust:** ${att.rootTrust.name}")
            appendLine("- **Bootloader Locked:** ${att.bootloaderLocked ?: "Unknown"}")
            appendLine("- **Verified Boot:** ${att.verifiedBootState?.name ?: "Unknown"}")
            appendLine("- **Challenge & Chain Verified:** ${att.challengeVerified && att.chainVerified}")
            att.proofOfPossessionVerified?.let { appendLine("- **Proof of Possession:** $it") }
            att.certificateActive?.let { appendLine("- **Certificate Active (CRL):** $it") }
            appendLine("- **Anti-Spoofing Probes:** ${att.antiSpoofingPassed}")
            att.osPatchLevel?.let { appendLine("- **OS Patch Level:** $it") }
            att.vendorPatchLevel?.let { appendLine("- **Vendor Patch Level:** $it") }
            att.bootPatchLevel?.let { appendLine("- **Boot Patch Level:** $it") }
            att.moduleHashSha256?.let { appendLine("- **Module Hash (SHA-256):** `$it`") }
        }
    }

    when (val integrity = uiState.integrity) {
        IntegrityUiState.Idle, IntegrityUiState.Loading -> Unit
        is IntegrityUiState.Failed -> {
            appendLine()
            appendLine("## Play Integrity")
            appendLine("- **Status:** FAILED (${integrity.error::class.simpleName})")
        }
        is IntegrityUiState.Verified -> {
            val verdict = integrity.verdict
            val levels = verdict.deviceLevels.joinToString(", ") { it.name }.ifEmpty { "None" }
            appendLine()
            appendLine("## Play Integrity")
            appendLine("- **Device Recognition:** $levels")
            appendLine("- **App Recognition:** ${verdict.appRecognition?.name ?: "Unknown"}")
            appendLine("- **App Licensing:** ${verdict.licensing?.name ?: "Unknown"}")
            appendLine("- **Play Protect:** ${verdict.playProtect?.name ?: "Unknown"}")
        }
    }
}.trimEnd()
