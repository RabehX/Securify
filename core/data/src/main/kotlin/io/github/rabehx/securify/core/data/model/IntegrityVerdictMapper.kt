package io.github.rabehx.securify.core.data.model

import io.github.rabehx.securify.core.model.AppLicensing
import io.github.rabehx.securify.core.model.AppRecognition
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.PlayProtectVerdict
import io.github.rabehx.securify.core.network.model.IntegrityResult

/** Turns the server's string verdicts into typed values; anything unrecognized becomes null. */
internal fun IntegrityResult.asExternalModel(): IntegrityVerdict {
    val detectedApps = accessRisk?.appsDetected
    return IntegrityVerdict(
        deviceLevels = buildSet {
            if (meetsBasicIntegrity) add(DeviceIntegrityLevel.Basic)
            if (meetsDeviceIntegrity) add(DeviceIntegrityLevel.Device)
            if (meetsStrongIntegrity) add(DeviceIntegrityLevel.Strong)
        },
        appRecognition = when (appVerdict) {
            "PLAY_RECOGNIZED" -> AppRecognition.PlayRecognized
            "UNRECOGNIZED_VERSION" -> AppRecognition.UnrecognizedVersion
            "UNEVALUATED" -> AppRecognition.Unevaluated
            else -> null
        },
        packageName = appIntegrity?.packageName,
        certificateSha256 = appIntegrity?.certificateSha256Digest?.firstOrNull(),
        licensing = when (licensingVerdict) {
            "LICENSED" -> AppLicensing.Licensed
            "UNLICENSED" -> AppLicensing.Unlicensed
            "UNEVALUATED" -> AppLicensing.Unevaluated
            else -> null
        },
        playProtect = when (playProtectVerdict) {
            "NO_ISSUES" -> PlayProtectVerdict.NoIssues
            "NO_DATA" -> PlayProtectVerdict.NoData
            "POSSIBLE_RISK" -> PlayProtectVerdict.PossibleRisk
            "MEDIUM_RISK", "WARNING" -> PlayProtectVerdict.MediumRisk
            "HIGH_RISK", "DANGEROUS" -> PlayProtectVerdict.HighRisk
            "UNEVALUATED" -> PlayProtectVerdict.Unevaluated
            else -> null
        },
        appAccessRiskEvaluated = detectedApps != null,
        riskyApps = detectedApps.orEmpty().filter(::isAccessRiskThreat),
    )
}

private fun isAccessRiskThreat(verdict: String): Boolean =
    verdict.endsWith("_CAPTURING") || verdict.endsWith("_CONTROLLING") || verdict.endsWith("_OVERLAYS")
