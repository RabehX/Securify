package io.github.rabehx.securify.feature.home

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.FingerprintScan
import io.github.lyxnx.compose.ui.tablericons.outline.Refresh
import io.github.lyxnx.compose.ui.tablericons.outline.Settings
import io.github.lyxnx.compose.ui.tablericons.outline.Share
import io.github.rabehx.securify.BuildConfig
import io.github.rabehx.securify.R
import io.github.rabehx.securify.ads.LocalAds
import io.github.rabehx.securify.core.designsystem.component.AppIconButton
import io.github.rabehx.securify.core.designsystem.component.AppScaffold
import io.github.rabehx.securify.core.designsystem.component.AppStateButton
import io.github.rabehx.securify.core.designsystem.component.DefaultMaxContentWidth
import io.github.rabehx.securify.core.designsystem.component.SectionTitle
import io.github.rabehx.securify.core.designsystem.component.TopAppBar
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.feature.home.component.DetectionList
import io.github.rabehx.securify.feature.home.component.DomainDetailsContent
import io.github.rabehx.securify.feature.home.component.DomainDetailsSheet
import io.github.rabehx.securify.feature.home.component.HardwareAttestationContent
import io.github.rabehx.securify.feature.home.component.HardwareAttestationSheet
import io.github.rabehx.securify.feature.home.component.IntegrityDetailsContent
import io.github.rabehx.securify.feature.home.component.IntegrityDetailsSheet
import io.github.rabehx.securify.feature.home.component.OverviewCard
import io.github.rabehx.securify.feature.home.component.titleRes

private val ExpandedTwoPaneMaxWidth = 1120.dp

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onOpenSettings = onOpenSettings,
        onScanDevice = viewModel::scanDevice,
        onScanDomain = viewModel::scanDomain,
        onCheckHardwareAttestation = viewModel::checkHardwareAttestation,
        onCheckPlayIntegrity = viewModel::checkPlayIntegrity,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onOpenSettings: () -> Unit,
    onScanDevice: () -> Unit,
    onScanDomain: (SecurityDomain) -> Unit,
    onCheckHardwareAttestation: () -> Unit,
    onCheckPlayIntegrity: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var detailsDomain by rememberSaveable { mutableStateOf<SecurityDomain?>(null) }
    var showHardwareDetails by rememberSaveable { mutableStateOf(false) }
    var showIntegrityDetails by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val shareTitle = stringResource(R.string.share_report)

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isExpandedWidth = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    // Center the scan button on phones held upright, where it is easiest to reach.
    val isCompactPortrait = !windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) &&
        windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

    val integrity = uiState.integrity
    val hardwareAttestation = uiState.hardwareAttestation
    val hasScanError = uiState.hasScanError

    fun selectDomain(domain: SecurityDomain) {
        detailsDomain = domain
        showHardwareDetails = false
        showIntegrityDetails = false
    }

    fun selectHardware() {
        detailsDomain = null
        showHardwareDetails = true
        showIntegrityDetails = false
    }

    fun selectIntegrity() {
        detailsDomain = null
        showHardwareDetails = false
        showIntegrityDetails = true
    }

    AppScaffold(
        title = R.string.overview,
        modifier = modifier,
        maxContentWidth = if (isExpandedWidth) ExpandedTwoPaneMaxWidth else DefaultMaxContentWidth,
        topBar = {
            TopAppBar(
                actions = {
                    if (uiState.hasResults) {
                        AppIconButton(
                            onClick = {
                                val reportText = formatScanReportMarkdown(
                                    uiState = uiState,
                                    versionName = BuildConfig.VERSION_NAME,
                                    isPlayFlavor = BuildConfig.IS_PLAY_STORE,
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, reportText)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, shareTitle))
                                }
                            },
                            icon = TablerIcons.Outline.Share,
                            contentDescription = R.string.share_report,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    AppIconButton(
                        onClick = onOpenSettings,
                        icon = TablerIcons.Outline.Settings,
                        contentDescription = R.string.settings,
                    )
                },
            )
        },
        floatingActionButtonPosition = if (isCompactPortrait) FabPosition.Center else FabPosition.End,
        floatingActionButton = {
            AppStateButton(
                onClick = onScanDevice,
                label = if (hasScanError) R.string.integrity_retry else R.string.integrity_run,
                icon = if (hasScanError) TablerIcons.Outline.Refresh else TablerIcons.Outline.FingerprintScan,
                loading = uiState.isScanning,
                completed = uiState.isScanCompleted,
                isError = hasScanError,
            )
        },
    ) {
        if (isExpandedWidth) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OverviewCard(
                        uiState = uiState,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    LocalAds.current?.NativeAd(modifier = Modifier.padding(bottom = 8.dp))
                    SectionTitle(R.string.detections)
                    DetectionList(
                        uiState = uiState,
                        onScanDomain = onScanDomain,
                        onCheckHardwareAttestation = onCheckHardwareAttestation,
                        onCheckPlayIntegrity = onCheckPlayIntegrity,
                        onShowDomainDetails = ::selectDomain,
                        onShowHardwareDetails = ::selectHardware,
                        onShowIntegrityDetails = ::selectIntegrity,
                    )
                }
                ExpandedDetailPane(
                    uiState = uiState,
                    selectedDomain = detailsDomain,
                    showHardwareDetails = showHardwareDetails,
                    showIntegrityDetails = showIntegrityDetails,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp),
                )
            }
        } else {
            OverviewCard(
                uiState = uiState,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            LocalAds.current?.NativeAd(modifier = Modifier.padding(bottom = 8.dp))
            SectionTitle(R.string.detections)
            DetectionList(
                uiState = uiState,
                onScanDomain = onScanDomain,
                onCheckHardwareAttestation = onCheckHardwareAttestation,
                onCheckPlayIntegrity = onCheckPlayIntegrity,
                onShowDomainDetails = ::selectDomain,
                onShowHardwareDetails = ::selectHardware,
                onShowIntegrityDetails = ::selectIntegrity,
            )
        }
        // Leave room so the floating scan button never covers the last item.
        Spacer(Modifier.height(84.dp))

        // On compact/medium screens, sheets float inside the scaffold so they blur the screen behind them.
        if (!isExpandedWidth) {
            detailsDomain?.let { domain ->
                DomainDetailsSheet(
                    domain = domain,
                    report = uiState.domainReports[domain],
                    onDismissRequest = { detailsDomain = null },
                )
            }
            if (showHardwareDetails && hardwareAttestation is HardwareAttestationUiState.Verified) {
                HardwareAttestationSheet(
                    attestation = hardwareAttestation.attestation,
                    onDismissRequest = { showHardwareDetails = false },
                )
            }
            if (showIntegrityDetails && integrity is IntegrityUiState.Verified) {
                IntegrityDetailsSheet(
                    verdict = integrity.verdict,
                    onDismissRequest = { showIntegrityDetails = false },
                )
            }
        }
    }
}

@Composable
private fun ExpandedDetailPane(
    uiState: HomeUiState,
    selectedDomain: SecurityDomain?,
    showHardwareDetails: Boolean,
    showIntegrityDetails: Boolean,
    modifier: Modifier = Modifier,
) {
    val autoDomain = selectedDomain
        ?: uiState.domainReports.entries.firstOrNull { it.value.threats.isNotEmpty() }?.key

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        when {
            selectedDomain != null && selectedDomain in uiState.domainReports -> {
                DetailPaneFrame(titleRes = selectedDomain.titleRes) {
                    DomainDetailsContent(
                        domain = selectedDomain,
                        report = uiState.domainReports[selectedDomain],
                        scrollable = false,
                    )
                }
            }
            showHardwareDetails && uiState.hardwareAttestation is HardwareAttestationUiState.Verified -> {
                DetailPaneFrame(titleRes = R.string.hardware_attestation) {
                    HardwareAttestationContent(
                        attestation = uiState.hardwareAttestation.attestation,
                        scrollable = false,
                    )
                }
            }
            showIntegrityDetails && uiState.integrity is IntegrityUiState.Verified -> {
                DetailPaneFrame(titleRes = R.string.play_integrity) {
                    IntegrityDetailsContent(
                        verdict = uiState.integrity.verdict,
                        scrollable = false,
                    )
                }
            }
            autoDomain != null -> {
                DetailPaneFrame(titleRes = autoDomain.titleRes) {
                    DomainDetailsContent(
                        domain = autoDomain,
                        report = uiState.domainReports[autoDomain],
                        scrollable = false,
                    )
                }
            }
            uiState.hardwareAttestation is HardwareAttestationUiState.Verified -> {
                DetailPaneFrame(titleRes = R.string.hardware_attestation) {
                    HardwareAttestationContent(
                        attestation = uiState.hardwareAttestation.attestation,
                        scrollable = false,
                    )
                }
            }
            uiState.integrity is IntegrityUiState.Verified -> {
                DetailPaneFrame(titleRes = R.string.play_integrity) {
                    IntegrityDetailsContent(
                        verdict = uiState.integrity.verdict,
                        scrollable = false,
                    )
                }
            }
            uiState.domainReports.isNotEmpty() -> {
                val firstDomain = uiState.domainReports.keys.first()
                DetailPaneFrame(titleRes = firstDomain.titleRes) {
                    DomainDetailsContent(
                        domain = firstDomain,
                        report = uiState.domainReports[firstDomain],
                        scrollable = false,
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 260.dp)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.details_select_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailPaneFrame(
    titleRes: Int,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        Spacer(Modifier.height(8.dp))
        content()
    }
}
