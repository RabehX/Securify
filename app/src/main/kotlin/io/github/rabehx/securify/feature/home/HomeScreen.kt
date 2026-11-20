package io.github.rabehx.securify.feature.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.FingerprintScan
import io.github.lyxnx.compose.ui.tablericons.outline.Refresh
import io.github.lyxnx.compose.ui.tablericons.outline.Settings
import io.github.rabehx.securify.R
import io.github.rabehx.securify.ads.LocalAds
import io.github.rabehx.securify.core.designsystem.component.AppIconButton
import io.github.rabehx.securify.core.designsystem.component.AppScaffold
import io.github.rabehx.securify.core.designsystem.component.AppStateButton
import io.github.rabehx.securify.core.designsystem.component.SectionTitle
import io.github.rabehx.securify.core.designsystem.component.TopAppBar
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.feature.home.component.DetectionList
import io.github.rabehx.securify.feature.home.component.DomainDetailsSheet
import io.github.rabehx.securify.feature.home.component.IntegrityDetailsSheet
import io.github.rabehx.securify.feature.home.component.OverviewCard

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
        onCheckPlayIntegrity = viewModel::checkPlayIntegrity,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onOpenSettings: () -> Unit,
    onScanDevice: () -> Unit,
    onScanDomain: (SecurityDomain) -> Unit,
    onCheckPlayIntegrity: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var detailsDomain by rememberSaveable { mutableStateOf<SecurityDomain?>(null) }
    var showIntegrityDetails by rememberSaveable { mutableStateOf(false) }

    // Center the scan button on phones held upright, where it is easiest to reach.
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isCompactPortrait = !windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) &&
        windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

    val integrity = uiState.integrity
    val hasScanError = integrity is IntegrityUiState.Failed || uiState.failedDomains.isNotEmpty()

    AppScaffold(
        title = R.string.overview,
        modifier = modifier,
        topBar = {
            TopAppBar(
                actions = {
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
        OverviewCard(
            uiState = uiState,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        LocalAds.current?.NativeAd(modifier = Modifier.padding(bottom = 8.dp))
        SectionTitle(R.string.detections)
        DetectionList(
            uiState = uiState,
            onScanDomain = onScanDomain,
            onCheckPlayIntegrity = onCheckPlayIntegrity,
            onShowDomainDetails = { detailsDomain = it },
            onShowIntegrityDetails = { showIntegrityDetails = true },
        )
        // Leave room so the floating scan button never covers the last item.
        Spacer(Modifier.height(84.dp))

        // Inside the scaffold, so the sheets can blur the screen behind them.
        detailsDomain?.let { domain ->
            DomainDetailsSheet(
                domain = domain,
                report = uiState.domainReports[domain],
                onDismissRequest = { detailsDomain = null },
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
