package io.github.rabehx.securify

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.theme.AppTheme
import io.github.rabehx.securify.core.model.AppLicensing
import io.github.rabehx.securify.core.model.AppRecognition
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import io.github.rabehx.securify.feature.home.HomeScreen
import io.github.rabehx.securify.feature.home.HomeUiState
import io.github.rabehx.securify.feature.home.IntegrityUiState
import io.github.rabehx.securify.feature.settings.SettingsScreen
import io.github.rabehx.securify.feature.settings.SettingsUiState

private val cleanDomainReports = mapOf(
    SecurityDomain.Root to ScanReport(threats = emptyList()),
    SecurityDomain.Injection to ScanReport(threats = emptyList()),
    SecurityDomain.Framework to ScanReport(threats = emptyList()),
    SecurityDomain.Emulator to ScanReport(threats = emptyList()),
    SecurityDomain.Integrity to ScanReport(threats = emptyList()),
)

private val sampleIntegrityVerdict = IntegrityVerdict(
    deviceLevels = DeviceIntegrityLevel.entries.toSet(),
    appRecognition = AppRecognition.PlayRecognized,
    licensing = AppLicensing.Licensed,
)

private val fullyProtectedUiState = HomeUiState(
    integrity = IntegrityUiState.Verified(sampleIntegrityVerdict),
    domainReports = cleanDomainReports,
    isScanCompleted = true,
)

private val rootThreats = listOf(
    Threat(code = "SU_BINARY_FOUND", evidence = "/system/bin/su"),
    Threat(code = "KERNEL_SU_DETECTED", evidence = "ksu active"),
)

private val injectionThreats = listOf(
    Threat(code = "FRIDA_ARTIFACT_FOUND", evidence = "frida-agent.so"),
    Threat(code = "INLINE_HOOK_DETECTED", evidence = "libc.so hook"),
)

private val threatsDomainReports = mapOf(
    SecurityDomain.Root to ScanReport(threats = rootThreats),
    SecurityDomain.Injection to ScanReport(threats = injectionThreats),
    SecurityDomain.Framework to ScanReport(threats = emptyList()),
    SecurityDomain.Emulator to ScanReport(threats = emptyList()),
    SecurityDomain.Integrity to ScanReport(threats = emptyList()),
)

private val threatsDetectedUiState = HomeUiState(
    integrity = IntegrityUiState.Verified(sampleIntegrityVerdict),
    domainReports = threatsDomainReports,
    isScanCompleted = true,
)

private val sampleUserData = UserData(
    themeMode = ThemeMode.DARK,
    amoledTheme = true,
    dynamicColor = false,
    themeSeedColor = UserData.DEFAULT_THEME_SEED_COLOR,
    backdropEffect = BackdropEffect.BLUR,
)

class AppScreenshotTest {

    @PreviewTest
    @Preview(
        name = "01_SecurityAudit_Protected",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun SecurityAuditProtectedPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides Backdrop.Blur,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = fullyProtectedUiState,
                        onOpenSettings = {},
                        onScanDevice = {},
                        onScanDomain = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "02_ThreatDetection_Findings",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun ThreatDetectionFindingsPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides Backdrop.Blur,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = threatsDetectedUiState,
                        onOpenSettings = {},
                        onScanDevice = {},
                        onScanDomain = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "03_PlayIntegrity_Attestation",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun PlayIntegrityAttestationPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF00796B,
            useAmoledTheme = false,
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides Backdrop.Blur,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = fullyProtectedUiState,
                        onOpenSettings = {},
                        onScanDevice = {},
                        onScanDomain = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "04_Amoled_Blur",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun AmoledBlurPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF6750A4,
            useAmoledTheme = true,
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides Backdrop.Blur,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = fullyProtectedUiState,
                        onOpenSettings = {},
                        onScanDevice = {},
                        onScanDomain = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "05_Settings_Customization",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun SettingsCustomizationPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = UserData.DEFAULT_THEME_SEED_COLOR,
            useAmoledTheme = true,
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides Backdrop.Blur,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(
                        uiState = SettingsUiState.Success(sampleUserData, Language.SYSTEM),
                        onBack = {},
                        dynamicColorAvailable = true,
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "06_Arabic_Localization",
        locale = "ar",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun ArabicLocalizationPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides Backdrop.Blur,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = fullyProtectedUiState,
                        onOpenSettings = {},
                        onScanDevice = {},
                        onScanDomain = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }
}
