package io.github.rabehx.securify.feature.home.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.component.AdaptiveHeadline
import io.github.rabehx.securify.core.designsystem.component.ProgressCard
import io.github.rabehx.securify.feature.home.DeviceOverviewStatus
import io.github.rabehx.securify.feature.home.HomeUiState

@get:StringRes
private val DeviceOverviewStatus.labelRes: Int
    get() = when (this) {
        DeviceOverviewStatus.Idle -> R.string.status_ready_to_scan
        DeviceOverviewStatus.Scanning -> R.string.status_scanning
        DeviceOverviewStatus.FullyProtected -> R.string.status_fully_protected
        DeviceOverviewStatus.DeviceProtected -> R.string.status_device_protected
        DeviceOverviewStatus.BasicProtection -> R.string.status_basic_protection
        DeviceOverviewStatus.ThreatsDetected -> R.string.status_threats_detected
        DeviceOverviewStatus.NotProtected -> R.string.status_not_protected
        DeviceOverviewStatus.Error -> R.string.status_check_failed
    }

private val DeviceOverviewStatus.fillFraction: Float
    get() = when (this) {
        DeviceOverviewStatus.Idle -> 0.16f
        DeviceOverviewStatus.Scanning -> 0.48f
        DeviceOverviewStatus.FullyProtected -> 1f
        DeviceOverviewStatus.DeviceProtected -> 0.66f
        DeviceOverviewStatus.BasicProtection -> 0.33f
        DeviceOverviewStatus.ThreatsDetected -> 0.2f
        DeviceOverviewStatus.NotProtected -> 0.16f
        DeviceOverviewStatus.Error -> 0.16f
    }

@Composable
fun OverviewCard(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val overview = uiState.overviewStatus

    val trackColor: Color
    val fillColor: Color
    val targetContentColor: Color
    when (overview) {
        DeviceOverviewStatus.Idle -> {
            trackColor = colors.surfaceContainerHigh
            fillColor = colors.surfaceContainerHighest
            targetContentColor = colors.onSurface
        }
        DeviceOverviewStatus.Scanning, DeviceOverviewStatus.BasicProtection -> {
            trackColor = colors.secondaryContainer.copy(alpha = 0.35f)
            fillColor = colors.secondaryContainer
            targetContentColor = colors.onSecondaryContainer
        }
        DeviceOverviewStatus.FullyProtected -> {
            trackColor = colors.primaryContainer.copy(alpha = 0.35f)
            fillColor = colors.primaryContainer
            targetContentColor = colors.onPrimaryContainer
        }
        DeviceOverviewStatus.DeviceProtected -> {
            trackColor = colors.primaryContainer.copy(alpha = 0.35f)
            fillColor = colors.primaryContainer.copy(alpha = 0.85f)
            targetContentColor = colors.onPrimaryContainer
        }
        DeviceOverviewStatus.ThreatsDetected, DeviceOverviewStatus.NotProtected, DeviceOverviewStatus.Error -> {
            trackColor = colors.errorContainer.copy(alpha = 0.35f)
            fillColor = colors.errorContainer
            targetContentColor = colors.onErrorContainer
        }
    }
    val contentColor by animateColorAsState(targetContentColor, label = "overviewContentColor")

    val title = stringResource(R.string.app_name)

    ProgressCard(
        fillFraction = overview.fillFraction,
        trackColor = trackColor,
        fillColor = fillColor,
        modifier = modifier.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedContent(
                targetState = overview,
                transitionSpec = {
                    (fadeIn(tween(220, delayMillis = 90)) + scaleIn(tween(220, delayMillis = 90), initialScale = 0.92f))
                        .togetherWith(fadeOut(tween(90)))
                },
                label = "overviewHeadline",
            ) { target ->
                AdaptiveHeadline(
                    text = target.labelRes,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = contentColor,
                )
            }
        }
    }
}
