package io.github.rabehx.securify.core.data.model

import io.github.rabehx.securify.core.model.AppLicensing
import io.github.rabehx.securify.core.model.AppRecognition
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.PlayProtectVerdict
import io.github.rabehx.securify.core.network.model.AccountDetails
import io.github.rabehx.securify.core.network.model.AppAccessRisk
import io.github.rabehx.securify.core.network.model.AppIntegrity
import io.github.rabehx.securify.core.network.model.DeviceIntegrity
import io.github.rabehx.securify.core.network.model.EnvironmentDetails
import io.github.rabehx.securify.core.network.model.IntegrityResult
import org.junit.Assert.assertEquals
import org.junit.Test

class IntegrityVerdictMapperTest {

    @Test
    fun `maps every known verdict to its typed value`() {
        val result = IntegrityResult(
            deviceIntegrity = DeviceIntegrity(
                listOf(IntegrityResult.MEETS_BASIC_INTEGRITY, IntegrityResult.MEETS_DEVICE_INTEGRITY),
            ),
            appIntegrity = AppIntegrity(
                appRecognitionVerdict = "PLAY_RECOGNIZED",
                packageName = "io.github.rabehx.securify",
                certificateSha256Digest = listOf("abc", "def"),
            ),
            accountDetails = AccountDetails(appLicensingVerdict = "UNLICENSED"),
            environmentDetails = EnvironmentDetails(
                playProtectVerdict = "WARNING",
                appAccessRiskVerdict = AppAccessRisk(appsDetected = listOf("KNOWN_CAPTURING")),
            ),
        )

        assertEquals(
            IntegrityVerdict(
                deviceLevels = setOf(DeviceIntegrityLevel.Basic, DeviceIntegrityLevel.Device),
                appRecognition = AppRecognition.PlayRecognized,
                packageName = "io.github.rabehx.securify",
                certificateSha256 = "abc",
                licensing = AppLicensing.Unlicensed,
                playProtect = PlayProtectVerdict.MediumRisk,
                appAccessRiskEvaluated = true,
                riskyApps = listOf("KNOWN_CAPTURING"),
            ),
            result.asExternalModel(),
        )
    }

    @Test
    fun `maps all official Play Protect verdicts and legacy aliases`() {
        val cases = mapOf(
            "NO_ISSUES" to PlayProtectVerdict.NoIssues,
            "NO_DATA" to PlayProtectVerdict.NoData,
            "POSSIBLE_RISK" to PlayProtectVerdict.PossibleRisk,
            "MEDIUM_RISK" to PlayProtectVerdict.MediumRisk,
            "WARNING" to PlayProtectVerdict.MediumRisk,
            "HIGH_RISK" to PlayProtectVerdict.HighRisk,
            "DANGEROUS" to PlayProtectVerdict.HighRisk,
            "UNEVALUATED" to PlayProtectVerdict.Unevaluated,
            "FUTURE_VALUE" to null,
        )

        cases.forEach { (raw, expected) ->
            val result = IntegrityResult(environmentDetails = EnvironmentDetails(playProtectVerdict = raw))
            assertEquals("for $raw", expected, result.asExternalModel().playProtect)
        }
    }

    @Test
    fun `filters benign appAccessRisk installed markers and marks evaluated state`() {
        val clean = IntegrityResult(
            environmentDetails = EnvironmentDetails(
                appAccessRiskVerdict = AppAccessRisk(
                    appsDetected = listOf("KNOWN_INSTALLED", "UNKNOWN_INSTALLED"),
                ),
            ),
        ).asExternalModel()

        assertEquals(true, clean.appAccessRiskEvaluated)
        assertEquals(emptyList<String>(), clean.riskyApps)

        val threatening = IntegrityResult(
            environmentDetails = EnvironmentDetails(
                appAccessRiskVerdict = AppAccessRisk(
                    appsDetected = listOf("KNOWN_INSTALLED", "UNKNOWN_OVERLAYS", "UNKNOWN_CONTROLLING"),
                ),
            ),
        ).asExternalModel()

        assertEquals(true, threatening.appAccessRiskEvaluated)
        assertEquals(listOf("UNKNOWN_OVERLAYS", "UNKNOWN_CONTROLLING"), threatening.riskyApps)
    }

    @Test
    fun `unknown or missing verdicts become null`() {
        val result = IntegrityResult(
            appIntegrity = AppIntegrity(appRecognitionVerdict = "SOMETHING_NEW"),
            accountDetails = AccountDetails(appLicensingVerdict = "SOMETHING_NEW"),
        )

        assertEquals(IntegrityVerdict(), result.asExternalModel())
    }
}
