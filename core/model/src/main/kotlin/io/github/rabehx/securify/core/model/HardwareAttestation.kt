package io.github.rabehx.securify.core.model

/**
 * Offline Android Keystore hardware attestation result (`TEE` / `StrongBox`).
 */
data class HardwareAttestation(
    val isVerified: Boolean = false,
    val attestationSecurityLevel: HardwareSecurityLevel,
    val keyMintSecurityLevel: HardwareSecurityLevel,
    val bootloaderLocked: Boolean? = null,
    val verifiedBootState: VerifiedBootState? = null,
    val rootOfTrustHardwareEnforced: Boolean = false,
    val challengeVerified: Boolean = false,
    val chainVerified: Boolean = false,
    val rootTrust: HardwareRootTrust = HardwareRootTrust.Unverified,
    val provisioningMethod: HardwareProvisioningMethod = HardwareProvisioningMethod.Unknown,
    val halGeneration: String? = null,
    val certificateActive: Boolean? = null,
    val proofOfPossessionVerified: Boolean? = null,
    val strongBoxCrossCheckPassed: Boolean? = null,
    val antiSpoofingPassed: Boolean = true,
    val osPatchLevel: String? = null,
    val vendorPatchLevel: String? = null,
    val bootPatchLevel: String? = null,
    val verifiedBootHash: String? = null,
    val moduleHashSha256: String? = null,
    val rootCertificateSha256: String? = null,
) {
    val isHardwareBacked: Boolean
        get() = attestationSecurityLevel != HardwareSecurityLevel.Software &&
            keyMintSecurityLevel != HardwareSecurityLevel.Software

    /** Locked bootloader with green (OEM) or yellow (custom AVB key, e.g. GrapheneOS) verified boot in TEE/StrongBox. */
    val hasLockedVerifiedBoot: Boolean
        get() = rootOfTrustHardwareEnforced &&
            bootloaderLocked == true &&
            (verifiedBootState == VerifiedBootState.Verified || verifiedBootState == VerifiedBootState.SelfSigned)

    /** Hardware-backed attestation with locked verified boot. */
    val meetsDeviceHardwareIntegrity: Boolean
        get() = isVerified && isHardwareBacked && hasLockedVerifiedBoot

    /** Hardware-backed attestation with OEM-locked green Verified Boot. */
    val meetsStrongHardwareIntegrity: Boolean
        get() = meetsDeviceHardwareIntegrity && verifiedBootState == VerifiedBootState.Verified
}

enum class HardwareSecurityLevel {
    Software,
    TrustedEnvironment,
    StrongBox,
}

enum class VerifiedBootState {
    Verified,
    SelfSigned,
    Unverified,
    Failed,
}

enum class HardwareRootTrust {
    GoogleHardwareRsa,
    GoogleHardwareEc2026,
    AospSoftware,
    SamsungKnox,
    CallerTrusted,
    OemOrUnknown,
    Unverified;

    val isTrustedHardware: Boolean
        get() = this == GoogleHardwareRsa || this == GoogleHardwareEc2026 || this == CallerTrusted
}

enum class HardwareProvisioningMethod {
    RemotelyProvisioned,
    FactoryProvisioned,
    Software,
    Unknown,
}
