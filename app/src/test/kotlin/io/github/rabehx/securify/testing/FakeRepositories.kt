package io.github.rabehx.securify.testing

import io.github.rabehx.securify.core.data.model.HardwareAttestationResult
import io.github.rabehx.securify.core.data.model.IntegrityCheckResult
import io.github.rabehx.securify.core.data.repository.DeviceScanResult
import io.github.rabehx.securify.core.data.repository.IntegrityRepository
import io.github.rabehx.securify.core.data.repository.LanguageRepository
import io.github.rabehx.securify.core.data.repository.LegalDocumentRepository
import io.github.rabehx.securify.core.data.repository.SecurityScanRepository
import io.github.rabehx.securify.core.data.repository.UserDataRepository
import io.github.rabehx.securify.core.model.HardwareAttestation
import io.github.rabehx.securify.core.model.HardwareProvisioningMethod
import io.github.rabehx.securify.core.model.HardwareRootTrust
import io.github.rabehx.securify.core.model.HardwareSecurityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.LegalDocument
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.UserData
import io.github.rabehx.securify.core.model.VerifiedBootState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeUserDataRepository(initial: UserData = UserData()) : UserDataRepository {
    override val userData: StateFlow<UserData>
        field = MutableStateFlow(initial)

    override suspend fun updateUserData(transform: (UserData) -> UserData) {
        userData.value = transform(userData.value)
    }
}

class FakeLanguageRepository : LanguageRepository {
    override val language: StateFlow<Language>
        field = MutableStateFlow(Language.SYSTEM)

    override fun setLanguage(language: Language) {
        this.language.value = language
    }

    override fun sync() = Unit
}

class FakeLegalDocumentRepository : LegalDocumentRepository {
    val documents = mutableMapOf<LegalDocument, String?>()
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun load(document: LegalDocument): String? {
        gate?.await()
        return documents[document]
    }
}

class FakeIntegrityRepository(
    override var isSupported: Boolean = true,
) : IntegrityRepository {
    var warmUpCalls = 0
    var checkCalls = 0

    /** What the next check returns. Leave it incomplete to keep a check running. */
    var nextResult = CompletableDeferred<IntegrityCheckResult>(IntegrityCheckResult.Success(IntegrityVerdict()))

    override suspend fun warmUp() {
        warmUpCalls++
    }

    override suspend fun checkIntegrity(): IntegrityCheckResult {
        checkCalls++
        return nextResult.await()
    }
}

internal fun sampleVerifiedHardwareAttestation() = HardwareAttestation(
    isVerified = true,
    attestationSecurityLevel = HardwareSecurityLevel.TrustedEnvironment,
    keyMintSecurityLevel = HardwareSecurityLevel.TrustedEnvironment,
    bootloaderLocked = true,
    verifiedBootState = VerifiedBootState.Verified,
    rootOfTrustHardwareEnforced = true,
    challengeVerified = true,
    chainVerified = true,
    rootTrust = HardwareRootTrust.GoogleHardwareEc2026,
    provisioningMethod = HardwareProvisioningMethod.RemotelyProvisioned,
    halGeneration = "KeyMint 4.0",
    certificateActive = true,
    proofOfPossessionVerified = true,
    strongBoxCrossCheckPassed = true,
)

class FakeSecurityScanRepository : SecurityScanRepository {
    val scanCalls = mutableListOf<SecurityDomain>()
    val failingDomains = mutableSetOf<SecurityDomain>()
    var hardwareCheckCalls = 0
    var hardwareAttestationResult: HardwareAttestationResult =
        HardwareAttestationResult.Success(sampleVerifiedHardwareAttestation())

    /** Set to make scans wait until it completes. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun scan(domain: SecurityDomain): ScanReport {
        scanCalls += domain
        gate?.await()
        if (domain in failingDomains) throw IllegalStateException("$domain probe failed")
        return ScanReport(threats = emptyList())
    }

    override suspend fun scanAll(): DeviceScanResult = DeviceScanResult(
        domainReports = SecurityDomain.entries.associateWith { domain -> runCatching { scan(domain) } },
        hardwareAttestation = hardwareAttestationResult,
    )

    override suspend fun checkHardwareAttestation(): HardwareAttestationResult {
        hardwareCheckCalls++
        gate?.await()
        return hardwareAttestationResult
    }
}
