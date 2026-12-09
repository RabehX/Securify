package io.github.rabehx.securify

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.theme.AppTheme
import io.github.rabehx.securify.core.model.AppLicensing
import io.github.rabehx.securify.core.model.AppRecognition
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.HardwareAttestation
import io.github.rabehx.securify.core.model.HardwareProvisioningMethod
import io.github.rabehx.securify.core.model.HardwareRootTrust
import io.github.rabehx.securify.core.model.HardwareSecurityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.PlayProtectVerdict
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThreatSeverity
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import io.github.rabehx.securify.core.model.VerifiedBootState
import io.github.rabehx.securify.feature.home.HardwareAttestationUiState
import io.github.rabehx.securify.feature.home.HomeScreen
import io.github.rabehx.securify.feature.home.HomeUiState
import io.github.rabehx.securify.feature.home.IntegrityUiState
import io.github.rabehx.securify.feature.home.component.DomainDetailsContent
import io.github.rabehx.securify.feature.home.component.HardwareAttestationContent
import io.github.rabehx.securify.feature.home.component.IntegrityDetailsContent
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
    playProtect = PlayProtectVerdict.NoIssues,
    appAccessRiskEvaluated = true,
    packageName = "io.github.rabehx.securify",
    certificateSha256 = "64:F1:E8:E1:9D:9E:38:DA:6E:F3:92:F6:D4:1C:5B:65",
)

private val detailedRootThreats = listOf(
    Threat(
        code = "ROOT_ARTIFACT_FOUND",
        evidence = "DFRoot runtime markers present: /dev/df, /dev/dflog",
        severity = ThreatSeverity.Critical,
    ),
    Threat(
        code = "SU_BINARY_FOUND",
        evidence = "/system/bin/su",
        severity = ThreatSeverity.High,
    ),
    Threat(
        code = "SUSPICIOUS_APP_INSTALLED",
        evidence = "df.root",
        severity = ThreatSeverity.Medium,
    ),
)

private val sampleHardwareAttestation = HardwareAttestation(
    isVerified = true,
    attestationSecurityLevel = HardwareSecurityLevel.StrongBox,
    keyMintSecurityLevel = HardwareSecurityLevel.StrongBox,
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
    osPatchLevel = "2026-11",
    vendorPatchLevel = "2026-11-05",
    bootPatchLevel = "2026-11-05",
    verifiedBootHash = "8f2d4e19a3b7c051e6d824f1a9c03b7e45d1f82a60b9c3e714a8d2f5b06e9c12",
    rootCertificateSha256 = "3E:E4:45:12:A1:AF:2B:EB:39:C8:89:49:0C:60:EA:3F:82:E4:3F:5D:5A:55:32:F5:AB:94:19:F6:76:CD:07:EC",
)

private val fullyProtectedUiState = HomeUiState(
    hardwareAttestation = HardwareAttestationUiState.Verified(sampleHardwareAttestation),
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
                        onCheckHardwareAttestation = {},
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
                        onCheckHardwareAttestation = {},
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
                        onCheckHardwareAttestation = {},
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
                        onCheckHardwareAttestation = {},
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
                        onCheckHardwareAttestation = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "07_DomainDetails_Threats",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun DomainDetailsThreatsPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                DomainDetailsContent(
                    domain = SecurityDomain.Root,
                    report = ScanReport(threats = detailedRootThreats),
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "08_DomainDetails_Arabic_RTL",
        locale = "ar",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun DomainDetailsArabicRtlPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF6750A4,
            useAmoledTheme = true,
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                DomainDetailsContent(
                    domain = SecurityDomain.Root,
                    report = ScanReport(threats = detailedRootThreats),
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "09_IntegrityDetails_Verdict",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun IntegrityDetailsVerdictPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF00796B,
            useAmoledTheme = true,
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                IntegrityDetailsContent(
                    verdict = sampleIntegrityVerdict,
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "10_Tablet_Adaptive_Layout",
        showBackground = true,
        device = "spec:width=1280dp,height=800dp,dpi=240",
    )
    @Composable
    fun TabletAdaptiveLayoutPreview() {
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
                        onCheckHardwareAttestation = {},
                        onCheckPlayIntegrity = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(
        name = "11_HardwareAttestation_Verdict",
        showBackground = true,
        device = "spec:width=1240px,height=2772px,dpi=560",
    )
    @Composable
    fun HardwareAttestationVerdictPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF00796B,
            useAmoledTheme = true,
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                HardwareAttestationContent(
                    attestation = sampleHardwareAttestation,
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
    }
}
