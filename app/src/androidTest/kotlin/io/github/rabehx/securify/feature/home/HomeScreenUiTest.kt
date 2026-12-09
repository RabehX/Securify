package io.github.rabehx.securify.feature.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.theme.AppTheme
import io.github.rabehx.securify.core.model.AppLicensing
import io.github.rabehx.securify.core.model.AppRecognition
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.PlayProtectVerdict
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThreatSeverity
import io.github.rabehx.securify.core.model.UserData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun idleState_triggersDeviceScanAndSettingsNavigation() {
        var scanClicked = false
        var settingsClicked = false

        composeRule.setContent {
            TestAppTheme {
                HomeScreen(
                    uiState = HomeUiState(),
                    onOpenSettings = { settingsClicked = true },
                    onScanDevice = { scanClicked = true },
                    onScanDomain = {},
                    onCheckHardwareAttestation = {},
                    onCheckPlayIntegrity = {},
                )
            }
        }

        val readyLabel = composeRule.activity.getString(R.string.status_ready_to_scan)
        val scanLabel = composeRule.activity.getString(R.string.integrity_run)
        val settingsDesc = composeRule.activity.getString(R.string.settings)

        composeRule.onNodeWithText(readyLabel).assertIsDisplayed()
        composeRule.onNodeWithText(scanLabel).performClick()
        assertTrue(scanClicked)

        composeRule.onNodeWithContentDescription(settingsDesc).performClick()
        assertTrue(settingsClicked)
    }

    @Test
    fun domainWithThreats_opensDetailsSheetWithLocalizedExplanationAndSeverity() {
        val threat = Threat(
            code = "ROOT_ARTIFACT_FOUND",
            evidence = "DFRoot runtime markers present: /dev/df, /dev/dflog",
            severity = ThreatSeverity.Critical,
        )
        val uiState = HomeUiState(
            domainReports = mapOf(SecurityDomain.Root to ScanReport(threats = listOf(threat))),
            isScanCompleted = true,
        )

        composeRule.setContent {
            TestAppTheme {
                HomeScreen(
                    uiState = uiState,
                    onOpenSettings = {},
                    onScanDevice = {},
                    onScanDomain = {},
                    onCheckHardwareAttestation = {},
                    onCheckPlayIntegrity = {},
                )
            }
        }

        val rootTitle = composeRule.activity.getString(R.string.domain_root)
        val threatTitle = composeRule.activity.getString(R.string.threat_root_artifact_found_title)
        val threatDesc = composeRule.activity.getString(R.string.threat_root_artifact_found_desc)
        val criticalLabel = composeRule.activity.getString(R.string.severity_critical)

        composeRule.onNodeWithText(rootTitle).performScrollTo().performClick()

        composeRule.onNodeWithText(threatTitle, substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(threatDesc, substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(criticalLabel, substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("ROOT_ARTIFACT_FOUND", substring = true).assertIsDisplayed()
    }

    @Test
    fun failedDomain_showsRetryAndRescansInsteadOfOpeningSheet() {
        var rescannedDomain: SecurityDomain? = null
        val uiState = HomeUiState(
            failedDomains = setOf(SecurityDomain.Injection),
        )

        composeRule.setContent {
            TestAppTheme {
                HomeScreen(
                    uiState = uiState,
                    onOpenSettings = {},
                    onScanDevice = {},
                    onScanDomain = { rescannedDomain = it },
                    onCheckHardwareAttestation = {},
                    onCheckPlayIntegrity = {},
                )
            }
        }

        val retryLabel = composeRule.activity.getString(R.string.integrity_retry)
        val injectionTitle = composeRule.activity.getString(R.string.domain_injection)

        composeRule.onNodeWithText(retryLabel).assertIsDisplayed()
        composeRule.onNodeWithText(injectionTitle).performScrollTo().performClick()

        assertEquals(SecurityDomain.Injection, rescannedDomain)
    }

    @Test
    fun verifiedPlayIntegrity_opensBreakdownSheetWithAccessibleStates() {
        val verdict = IntegrityVerdict(
            deviceLevels = setOf(DeviceIntegrityLevel.Basic, DeviceIntegrityLevel.Device),
            appRecognition = AppRecognition.PlayRecognized,
            licensing = AppLicensing.Licensed,
            playProtect = PlayProtectVerdict.NoIssues,
            appAccessRiskEvaluated = true,
            packageName = "io.github.rabehx.securify",
            certificateSha256 = "64:F1:E8:E1",
        )
        val uiState = HomeUiState(
            integrity = IntegrityUiState.Verified(verdict),
            isScanCompleted = true,
        )

        composeRule.setContent {
            TestAppTheme {
                HomeScreen(
                    uiState = uiState,
                    onOpenSettings = {},
                    onScanDevice = {},
                    onScanDomain = {},
                    onCheckHardwareAttestation = {},
                    onCheckPlayIntegrity = {},
                )
            }
        }

        val playIntegrityTitle = composeRule.activity.getString(R.string.play_integrity)
        val strongLabel = composeRule.activity.getString(R.string.integrity_strong)
        val deviceLabel = composeRule.activity.getString(R.string.integrity_device)
        val passedState = composeRule.activity.getString(R.string.integrity_verdict_passed)
        val notMetState = composeRule.activity.getString(R.string.integrity_verdict_not_met)
        val playProtectClean = composeRule.activity.getString(R.string.play_protect_clean)

        // Scroll fully past the floating action button so the last row is unobstructed.
        composeRule.onRoot().performTouchInput { swipeUp() }
        composeRule.onNodeWithText(playIntegrityTitle).performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNode(
            hasText(strongLabel) and SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, notMetState),
        ).assertIsDisplayed()
        composeRule.onNode(
            hasText(deviceLabel) and SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, passedState),
        ).assertIsDisplayed()
        composeRule.onNodeWithText(playProtectClean, substring = true)
            .assertIsDisplayed()
            .performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("64:F1:E8:E1").performScrollTo().assertIsDisplayed()
    }
}

@androidx.compose.runtime.Composable
private fun TestAppTheme(content: @androidx.compose.runtime.Composable () -> Unit) {
    AppTheme(
        useDarkTheme = false,
        seedColor = UserData.DEFAULT_THEME_SEED_COLOR,
        useAmoledTheme = false,
    ) {
        CompositionLocalProvider(LocalBackdrop provides Backdrop.None, content = content)
    }
}
