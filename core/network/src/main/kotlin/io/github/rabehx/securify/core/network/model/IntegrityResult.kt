package io.github.rabehx.securify.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class IntegrityResult(
    val requestDetails: RequestDetails? = null,
    val deviceIntegrity: DeviceIntegrity? = null,
    val appIntegrity: AppIntegrity? = null,
    val accountDetails: AccountDetails? = null,
    val environmentDetails: EnvironmentDetails? = null,
    val appAccessRisk: AppAccessRisk? = null,
    val error: String? = null,
) {
    val appVerdict: String?
        get() = appIntegrity?.appRecognitionVerdict

    val licensingVerdict: String?
        get() = accountDetails?.appLicensingVerdict

    val playProtectVerdict: String?
        get() = environmentDetails?.playProtectVerdict

    val accessRisk: AppAccessRisk?
        get() = environmentDetails?.appAccessRiskVerdict ?: environmentDetails?.appAccessRisk ?: appAccessRisk

    val meetsBasicIntegrity: Boolean
        get() = hasDeviceVerdict(MEETS_BASIC_INTEGRITY)

    val meetsDeviceIntegrity: Boolean
        get() = hasDeviceVerdict(MEETS_DEVICE_INTEGRITY)

    val meetsStrongIntegrity: Boolean
        get() = hasDeviceVerdict(MEETS_STRONG_INTEGRITY)

    private fun hasDeviceVerdict(verdict: String): Boolean =
        deviceIntegrity?.deviceRecognitionVerdict.orEmpty().contains(verdict)

    companion object {
        const val MEETS_BASIC_INTEGRITY = "MEETS_BASIC_INTEGRITY"
        const val MEETS_DEVICE_INTEGRITY = "MEETS_DEVICE_INTEGRITY"
        const val MEETS_STRONG_INTEGRITY = "MEETS_STRONG_INTEGRITY"
    }
}

@Serializable
data class RequestDetails(
    val requestPackageName: String? = null,
    val timestampMillis: String? = null,
    val requestHash: String? = null,
)

@Serializable
data class AppIntegrity(
    val appRecognitionVerdict: String? = null,
    val packageName: String? = null,
    val certificateSha256Digest: List<String>? = null,
    val versionCode: String? = null,
)

@Serializable
data class DeviceIntegrity(
    val deviceRecognitionVerdict: List<String>? = null,
    val recentDeviceActivity: RecentDeviceActivity? = null,
    val deviceAttributes: DeviceAttributes? = null,
)

@Serializable
data class DeviceAttributes(
    val sdkVersion: Int? = null,
)

@Serializable
data class RecentDeviceActivity(
    val deviceActivityLevel: String? = null,
)

@Serializable
data class AccountDetails(
    val appLicensingVerdict: String? = null,
)

@Serializable
data class EnvironmentDetails(
    val playProtectVerdict: String? = null,
    val appAccessRiskVerdict: AppAccessRisk? = null,
    val appAccessRisk: AppAccessRisk? = null,
)

@Serializable
data class AppAccessRisk(
    val appsDetected: List<String>? = null,
    val otherAppsCapture: String? = null,
    val otherAppsOverlays: String? = null,
    val otherAppsControlling: String? = null,
)
