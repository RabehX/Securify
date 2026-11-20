package io.github.rabehx.securify.core.model

/** What Google Play says about this device and this copy of the app. Unknown values are null. */
data class IntegrityVerdict(
    val deviceLevels: Set<DeviceIntegrityLevel> = emptySet(),
    val appRecognition: AppRecognition? = null,
    val packageName: String? = null,
    val certificateSha256: String? = null,
    val licensing: AppLicensing? = null,
    val playProtect: PlayProtectVerdict? = null,
    val appAccessRiskEvaluated: Boolean = false,
    /** Apps that could capture, overlay or control the screen; empty when none were found. */
    val riskyApps: List<String> = emptyList(),
) {
    val meetsBasicIntegrity: Boolean get() = DeviceIntegrityLevel.Basic in deviceLevels
    val meetsDeviceIntegrity: Boolean get() = DeviceIntegrityLevel.Device in deviceLevels
    val meetsStrongIntegrity: Boolean get() = DeviceIntegrityLevel.Strong in deviceLevels
}

enum class DeviceIntegrityLevel { Basic, Device, Strong }

enum class AppRecognition { PlayRecognized, UnrecognizedVersion, Unevaluated }

enum class AppLicensing { Licensed, Unlicensed, Unevaluated }

enum class PlayProtectVerdict { NoIssues, NoData, PossibleRisk, MediumRisk, HighRisk, Unevaluated }
