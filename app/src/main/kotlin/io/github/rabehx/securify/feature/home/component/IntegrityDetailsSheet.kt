package io.github.rabehx.securify.feature.home.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.AlertTriangle
import io.github.lyxnx.compose.ui.tablericons.outline.Check
import io.github.lyxnx.compose.ui.tablericons.outline.ShieldLock
import io.github.lyxnx.compose.ui.tablericons.outline.X
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.component.BottomSheet
import io.github.rabehx.securify.core.designsystem.theme.codeSmall
import io.github.rabehx.securify.core.model.AppLicensing
import io.github.rabehx.securify.core.model.AppRecognition
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.PlayProtectVerdict

@Composable
fun IntegrityDetailsSheet(
    verdict: IntegrityVerdict,
    onDismissRequest: () -> Unit,
) {
    BottomSheet(title = R.string.play_integrity, onDismissRequest = onDismissRequest) {
        IntegrityDetailsContent(verdict = verdict)
    }
}

@Composable
internal fun IntegrityDetailsContent(
    verdict: IntegrityVerdict,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DeviceRecognitionCard(verdict)
        PlayProtectCard(verdict.playProtect)
        AppAccessRiskCard(verdict.riskyApps, verdict.appAccessRiskEvaluated)
        AppIntegrityCard(verdict)
    }
}

@Composable
private fun DeviceRecognitionCard(verdict: IntegrityVerdict) {
    VerdictSurface(VerdictTone.Neutral) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VerdictLabel(R.string.device_recognition_verdict)
            IntegrityCheckRow(stringResource(R.string.integrity_strong), verdict.meetsStrongIntegrity)
            IntegrityCheckRow(stringResource(R.string.integrity_device), verdict.meetsDeviceIntegrity)
            IntegrityCheckRow(stringResource(R.string.integrity_basic), verdict.meetsBasicIntegrity)
        }
    }
}

@Composable
private fun PlayProtectCard(playProtect: PlayProtectVerdict?) {
    val tone = when (playProtect) {
        PlayProtectVerdict.NoIssues -> VerdictTone.Good
        PlayProtectVerdict.PossibleRisk, PlayProtectVerdict.MediumRisk, PlayProtectVerdict.HighRisk -> VerdictTone.Bad
        PlayProtectVerdict.NoData, PlayProtectVerdict.Unevaluated, null -> VerdictTone.Neutral
    }
    val icon = when (tone) {
        VerdictTone.Good -> TablerIcons.Outline.Check
        VerdictTone.Warning, VerdictTone.Bad -> TablerIcons.Outline.AlertTriangle
        VerdictTone.Neutral -> TablerIcons.Outline.ShieldLock
    }
    val subtitleRes = when (playProtect) {
        PlayProtectVerdict.NoIssues -> R.string.play_protect_clean
        PlayProtectVerdict.NoData -> R.string.play_protect_no_data
        PlayProtectVerdict.PossibleRisk -> R.string.play_protect_possible_risk
        PlayProtectVerdict.MediumRisk -> R.string.play_protect_warning
        PlayProtectVerdict.HighRisk -> R.string.play_protect_dangerous
        PlayProtectVerdict.Unevaluated, null -> R.string.integrity_verdict_unevaluated
    }

    VerdictCard(
        tone = tone,
        icon = icon,
        title = stringResource(R.string.play_protect_title),
        subtitle = stringResource(subtitleRes),
    )
}

@Composable
private fun AppAccessRiskCard(
    riskyApps: List<String>,
    evaluated: Boolean,
) {
    val hasRisk = riskyApps.isNotEmpty()
    VerdictCard(
        tone = if (hasRisk) VerdictTone.Bad else VerdictTone.Neutral,
        icon = when {
            hasRisk -> TablerIcons.Outline.AlertTriangle
            evaluated -> TablerIcons.Outline.Check
            else -> TablerIcons.Outline.ShieldLock
        },
        iconTint = if (!hasRisk && evaluated) MaterialTheme.colorScheme.primary else null,
        title = stringResource(R.string.app_access_risk_title),
        subtitle = when {
            hasRisk -> riskyApps.joinToString(", ")
            evaluated -> stringResource(R.string.app_access_risk_clean)
            else -> stringResource(R.string.integrity_verdict_unevaluated)
        },
    )
}

@Composable
private fun AppIntegrityCard(verdict: IntegrityVerdict) {
    val colors = MaterialTheme.colorScheme
    val unknownText = stringResource(R.string.unknown)
    val appVerdictLabel = when (verdict.appRecognition) {
        AppRecognition.PlayRecognized -> stringResource(R.string.integrity_verdict_play_recognized)
        AppRecognition.UnrecognizedVersion -> stringResource(R.string.integrity_verdict_unrecognized)
        AppRecognition.Unevaluated -> stringResource(R.string.integrity_verdict_unevaluated)
        null -> unknownText
    }
    val licenseRes = when (verdict.licensing) {
        AppLicensing.Licensed -> R.string.integrity_verdict_licensed
        AppLicensing.Unlicensed -> R.string.integrity_verdict_unlicensed
        AppLicensing.Unevaluated -> R.string.integrity_verdict_unevaluated
        null -> R.string.none
    }

    VerdictSurface(VerdictTone.Neutral) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            VerdictLabel(R.string.app_recognition_verdict)
            Text(
                text = appVerdictLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = verdict.packageName ?: unknownText,
                    style = MaterialTheme.typography.codeSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(8.dp))
            VerdictLabel(R.string.app_licensing_verdict)
            Text(
                text = stringResource(licenseRes),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
            )
            verdict.certificateSha256?.let { certSha ->
                Spacer(Modifier.height(8.dp))
                VerdictLabel(R.string.certificate_sha256)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = certSha,
                        style = MaterialTheme.typography.codeSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun VerdictCard(
    tone: VerdictTone,
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color? = null,
) {
    val colors = MaterialTheme.colorScheme
    val neutral = tone == VerdictTone.Neutral
    val content = when (tone) {
        VerdictTone.Good -> colors.onPrimaryContainer
        VerdictTone.Warning -> colors.onSecondaryContainer
        VerdictTone.Bad -> colors.onErrorContainer
        VerdictTone.Neutral -> colors.onSurface
    }
    VerdictSurface(tone) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint ?: if (neutral) colors.onSurfaceVariant else content,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.labelLarge, color = content)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (neutral) colors.onSurfaceVariant else content.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun VerdictLabel(@StringRes label: Int) {
    Text(
        text = stringResource(label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun IntegrityCheckRow(
    title: String,
    passed: Boolean,
) {
    val verdictState = stringResource(
        if (passed) R.string.integrity_verdict_passed else R.string.integrity_verdict_not_met,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { stateDescription = verdictState },
    ) {
        Icon(
            imageVector = if (passed) TablerIcons.Outline.Check else TablerIcons.Outline.X,
            contentDescription = null,
            tint = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (passed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
