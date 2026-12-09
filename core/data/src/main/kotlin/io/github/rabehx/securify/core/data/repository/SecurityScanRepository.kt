package io.github.rabehx.securify.core.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.rabehx.rei.Rei
import io.github.rabehx.rei.ReiConfig
import io.github.rabehx.rei.model.AttestationProvisioningMethod
import io.github.rabehx.rei.model.AttestationRootTrust
import io.github.rabehx.rei.model.AttestationSecurityLevel
import io.github.rabehx.rei.model.AttestationStatus
import io.github.rabehx.rei.model.CompanionAlgorithmStatus
import io.github.rabehx.rei.model.HardwareAttestationReport
import io.github.rabehx.rei.model.KeyAttestationOptions
import io.github.rabehx.rei.model.RevocationStatus
import io.github.rabehx.rei.model.ScanDomain
import io.github.rabehx.rei.model.SecurityReport
import io.github.rabehx.rei.model.Severity
import io.github.rabehx.rei.model.StrongBoxProbeStatus
import io.github.rabehx.rei.model.ThreatCode
import io.github.rabehx.rei.model.ThreatFinding
import io.github.rabehx.rei.model.Verdict
import io.github.rabehx.rei.model.VerifiedBootState as ReiVerifiedBootState
import io.github.rabehx.securify.core.common.di.IoDispatcher
import io.github.rabehx.securify.core.data.model.HardwareAttestationError
import io.github.rabehx.securify.core.data.model.HardwareAttestationResult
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Unified single-pass result covering every [SecurityDomain] and Hardware Key Attestation. */
data class DeviceScanResult(
    val domainReports: Map<SecurityDomain, Result<ScanReport>>,
    val hardwareAttestation: HardwareAttestationResult,
)

interface SecurityScanRepository {
    /** Scans one [domain] of the device off the main thread. */
    suspend fun scan(domain: SecurityDomain): ScanReport

    /** Scans every [SecurityDomain] and Hardware Key Attestation in a single Rei pass. */
    suspend fun scanAll(): DeviceScanResult

    /** Runs standalone Hardware Key Attestation via Rei. */
    suspend fun checkHardwareAttestation(): HardwareAttestationResult
}

/** Runs on-device security checks and Hardware Key Attestation via `io.github.rabehx:rei`. */
@Singleton
internal class ReiSecurityScanRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SecurityScanRepository {

    override suspend fun scan(domain: SecurityDomain): ScanReport =
        Rei.scan(
            context = context,
            first = domain.toReiDomain(),
            dispatcher = ioDispatcher,
        ).asExternalModel()

    override suspend fun scanAll(): DeviceScanResult =
        Rei.scan(
            context = context,
            config = ReiConfig(keyAttestationOptions = KeyAttestationOptions(preferStrongBox = true)),
            dispatcher = ioDispatcher,
        ).asExternalDeviceScan()

    override suspend fun checkHardwareAttestation(): HardwareAttestationResult = try {
        Rei.attestHardwareKey(
            context = context,
            options = KeyAttestationOptions(preferStrongBox = true),
            dispatcher = ioDispatcher,
        ).asExternalResult()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        HardwareAttestationResult.Failure(
            HardwareAttestationError.KeyStoreFailure(e.message ?: e::class.java.simpleName),
        )
    }
}

internal fun SecurityDomain.toReiDomain(): ScanDomain = when (this) {
    SecurityDomain.Root -> ScanDomain.ROOT
    SecurityDomain.Injection -> ScanDomain.INJECTION
    SecurityDomain.Framework -> ScanDomain.FRAMEWORK
    SecurityDomain.Emulator -> ScanDomain.EMULATOR
    SecurityDomain.Integrity -> ScanDomain.INTEGRITY
}

internal fun Severity.asExternalModel(): ThreatSeverity = when (this) {
    Severity.LOW -> ThreatSeverity.Low
    Severity.MEDIUM -> ThreatSeverity.Medium
    Severity.HIGH -> ThreatSeverity.High
    Severity.CRITICAL -> ThreatSeverity.Critical
}

internal fun SecurityReport.asExternalModel(): ScanReport {
    val resolved = verdict
    if (resolved == Verdict.INDETERMINATE) {
        error(indeterminateReason(domain = null))
    }
    return toDomainScanReport(domain = null, treatTamperAsActive = resolved == Verdict.DETECTED)
}

internal fun SecurityReport.asExternalDeviceScan(): DeviceScanResult {
    val crossDomainCorroborated = verdict == Verdict.DETECTED &&
        ScanDomain.entries.none { verdictFor(it) == Verdict.DETECTED }

    val domainReports = SecurityDomain.entries.associateWith { domain ->
        val reiDomain = domain.toReiDomain()
        val domainVerdict = verdictFor(reiDomain)
        if (domainVerdict == Verdict.INDETERMINATE) {
            Result.failure(IllegalStateException(indeterminateReason(reiDomain)))
        } else {
            val active = domainVerdict == Verdict.DETECTED ||
                (crossDomainCorroborated && threats.any {
                    it.code.domain == reiDomain && it.severity.level >= Severity.MEDIUM.level
                })
            Result.success(toDomainScanReport(reiDomain, treatTamperAsActive = active))
        }
    }
    val attestation = hardwareAttestation?.asExternalResult()
        ?: HardwareAttestationResult.Failure(HardwareAttestationError.Unsupported)
    return DeviceScanResult(domainReports = domainReports, hardwareAttestation = attestation)
}

internal fun HardwareAttestationReport.asExternalResult(): HardwareAttestationResult =
    if (status == AttestationStatus.UNAVAILABLE) {
        HardwareAttestationResult.Failure(HardwareAttestationError.Unsupported)
    } else {
        HardwareAttestationResult.Success(asExternalModel())
    }

internal fun HardwareAttestationReport.asExternalModel(): HardwareAttestation = HardwareAttestation(
    isVerified = status == AttestationStatus.VERIFIED,
    attestationSecurityLevel = attestationSecurityLevel.asExternalModel(),
    keyMintSecurityLevel = keyMintSecurityLevel.asExternalModel(),
    bootloaderLocked = isBootloaderLocked,
    verifiedBootState = verifiedBootState?.asExternalModel(),
    rootOfTrustHardwareEnforced = rootOfTrust != null && isHardwareBacked,
    challengeVerified = challengeVerified,
    chainVerified = chainVerified,
    rootTrust = rootTrust.asExternalModel(),
    provisioningMethod = provisioningMethod.asExternalModel(),
    halGeneration = halGenerationName.takeUnless { it == "Unknown" },
    certificateActive = when (revocation.status) {
        RevocationStatus.ACTIVE -> true
        RevocationStatus.REVOKED, RevocationStatus.SUSPENDED -> false
        RevocationStatus.NOT_CHECKED, RevocationStatus.PARSE_ERROR -> null
    },
    proofOfPossessionVerified = proofOfPossession?.verified,
    strongBoxCrossCheckPassed = when (strongBox.status) {
        StrongBoxProbeStatus.VERIFIED -> true
        StrongBoxProbeStatus.CONTRADICTION_DETECTED, StrongBoxProbeStatus.FAILED -> false
        StrongBoxProbeStatus.NOT_PROBED, StrongBoxProbeStatus.UNAVAILABLE -> null
    },
    antiSpoofingPassed = leafPublicKeyVerified &&
        strongBox.status != StrongBoxProbeStatus.CONTRADICTION_DETECTED &&
        companionAlgorithmStatus != CompanionAlgorithmStatus.AOSP_SOFTWARE_SPLIT &&
        companionAlgorithmStatus != CompanionAlgorithmStatus.CONTRADICTION_DETECTED &&
        findings.none { it.code == ThreatCode.TRICKY_STORE_ARTIFACT_DETECTED },
    osPatchLevel = osPatchLevelFormatted,
    vendorPatchLevel = vendorPatchLevelFormatted,
    bootPatchLevel = bootPatchLevelFormatted,
    verifiedBootHash = rootOfTrust?.verifiedBootHash?.takeIf(String::isNotBlank),
    moduleHashSha256 = moduleHashSha256?.takeIf(String::isNotBlank),
    rootCertificateSha256 = rootSpkiSha256?.takeIf(String::isNotBlank)?.toColonHex(),
)

private fun SecurityReport.indeterminateReason(domain: ScanDomain?): String =
    errorMessage
        ?: domain?.let { target -> indeterminateFindings.firstOrNull { it.originDomain == target }?.evidence }
        ?: indeterminateFindings.firstOrNull { it.originDomain == null }?.evidence
        ?: indeterminateFindings.firstOrNull()?.evidence
        ?: "Security scan failed: $status"

private fun SecurityReport.toDomainScanReport(domain: ScanDomain?, treatTamperAsActive: Boolean): ScanReport {
    fun List<ThreatFinding>.forScope() = if (domain == null) this else filter { it.code.domain == domain }

    val tamper = threats.forScope().map { it.asExternalModel(FindingCategory.Tamper) }
    val advisories = (
        policyWarnings.forScope().map { it.asExternalModel(FindingCategory.Policy) } +
            environmentNotices.forScope().map { it.asExternalModel(FindingCategory.Environment) } +
            if (treatTamperAsActive) emptyList() else tamper
        ).sortedByDescending { it.severity }

    return ScanReport(
        threats = if (treatTamperAsActive) tamper.sortedByDescending { it.severity } else emptyList(),
        advisories = advisories,
    )
}

private fun ThreatFinding.asExternalModel(category: FindingCategory) = Threat(
    code = code.name,
    evidence = evidence?.takeIf(String::isNotBlank),
    severity = severity.asExternalModel(),
    category = category,
)

private fun AttestationSecurityLevel.asExternalModel(): HardwareSecurityLevel = when (this) {
    AttestationSecurityLevel.STRONGBOX -> HardwareSecurityLevel.StrongBox
    AttestationSecurityLevel.TRUSTED_ENVIRONMENT -> HardwareSecurityLevel.TrustedEnvironment
    AttestationSecurityLevel.SOFTWARE, AttestationSecurityLevel.UNKNOWN -> HardwareSecurityLevel.Software
}

private fun ReiVerifiedBootState.asExternalModel(): VerifiedBootState = when (this) {
    ReiVerifiedBootState.VERIFIED -> VerifiedBootState.Verified
    ReiVerifiedBootState.SELF_SIGNED -> VerifiedBootState.SelfSigned
    ReiVerifiedBootState.UNVERIFIED -> VerifiedBootState.Unverified
    ReiVerifiedBootState.FAILED -> VerifiedBootState.Failed
}

private fun AttestationRootTrust.asExternalModel(): HardwareRootTrust = when (this) {
    AttestationRootTrust.GOOGLE_HARDWARE_RSA -> HardwareRootTrust.GoogleHardwareRsa
    AttestationRootTrust.GOOGLE_HARDWARE_EC_2026 -> HardwareRootTrust.GoogleHardwareEc2026
    AttestationRootTrust.AOSP_SOFTWARE -> HardwareRootTrust.AospSoftware
    AttestationRootTrust.SAMSUNG_KNOX_SAK -> HardwareRootTrust.SamsungKnox
    AttestationRootTrust.CALLER_TRUSTED -> HardwareRootTrust.CallerTrusted
    AttestationRootTrust.OEM_OR_UNKNOWN -> HardwareRootTrust.OemOrUnknown
    AttestationRootTrust.UNVERIFIED -> HardwareRootTrust.Unverified
}

private fun AttestationProvisioningMethod.asExternalModel(): HardwareProvisioningMethod = when (this) {
    AttestationProvisioningMethod.REMOTELY_PROVISIONED -> HardwareProvisioningMethod.RemotelyProvisioned
    AttestationProvisioningMethod.FACTORY_PROVISIONED -> HardwareProvisioningMethod.FactoryProvisioned
    AttestationProvisioningMethod.SOFTWARE -> HardwareProvisioningMethod.Software
    AttestationProvisioningMethod.UNKNOWN -> HardwareProvisioningMethod.Unknown
}

private fun String.toColonHex(): String {
    val clean = replace(":", "").uppercase(Locale.ROOT)
    return if (clean.length >= 2 && clean.length % 2 == 0) clean.chunked(2).joinToString(":") else clean
}
