package io.github.rabehx.securify.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.AlertTriangle
import io.github.lyxnx.compose.ui.tablericons.outline.Check
import io.github.lyxnx.compose.ui.tablericons.outline.InfoCircle
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.component.BottomSheet
import io.github.rabehx.securify.core.designsystem.theme.codeSmall
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import io.github.rabehx.securify.core.model.ThreatSeverity

/** Explains a security domain and lists what its last scan found. */
@Composable
fun DomainDetailsSheet(
    domain: SecurityDomain,
    report: ScanReport?,
    onDismissRequest: () -> Unit,
) {
    BottomSheet(title = domain.titleRes, onDismissRequest = onDismissRequest) {
        DomainDetailsContent(domain = domain, report = report)
    }
}

@Composable
internal fun DomainDetailsContent(
    domain: SecurityDomain,
    report: ScanReport?,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val threats = report?.threats.orEmpty()
    val advisories = report?.advisories.orEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(domain.descriptionRes),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
        )

        if (threats.isEmpty()) {
            VerdictSurface(VerdictTone.Good) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                ) {
                    Icon(
                        imageVector = TablerIcons.Outline.Check,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.no_threats_detected),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer,
                    )
                }
            }
        }

        threats.forEach { threat -> ThreatCard(threat) }

        if (advisories.isNotEmpty()) {
            Text(
                text = stringResource(R.string.domain_advisories_title),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier.padding(top = 6.dp),
            )
            advisories.forEach { advisory -> AdvisoryCard(advisory) }
        }
    }
}

@Composable
private fun ThreatCard(threat: Threat) {
    val colors = MaterialTheme.colorScheme
    val isHighRisk = threat.severity == ThreatSeverity.High || threat.severity == ThreatSeverity.Critical
    val tone = if (isHighRisk) VerdictTone.Bad else VerdictTone.Warning
    val contentColor = if (isHighRisk) colors.onErrorContainer else colors.onSecondaryContainer
    val badgeBg = if (isHighRisk) {
        colors.error.copy(alpha = 0.16f)
    } else {
        colors.onSecondaryContainer.copy(alpha = 0.12f)
    }
    val copy = threatCopyFor(threat.code)

    VerdictSurface(tone) {
        Row(modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Icon(
                imageVector = if (isHighRisk) TablerIcons.Outline.AlertTriangle else TablerIcons.Outline.InfoCircle,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = copy?.let { stringResource(it.titleRes) } ?: threat.code,
                        style = MaterialTheme.typography.titleSmall,
                        color = contentColor,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = badgeBg,
                    ) {
                        Text(
                            text = stringResource(threat.severity.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = stringResource(copy?.descriptionRes ?: R.string.threat_unknown_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.9f),
                )

                val technicalDetail = threat.evidence?.let { "${threat.code} · $it" } ?: threat.code
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = technicalDetail,
                        style = MaterialTheme.typography.codeSmall,
                        color = contentColor.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdvisoryCard(advisory: Threat) {
    val colors = MaterialTheme.colorScheme
    val contentColor = colors.onSurface
    val copy = threatCopyFor(advisory.code)

    VerdictSurface(VerdictTone.Neutral) {
        Row(modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Icon(
                imageVector = TablerIcons.Outline.InfoCircle,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = copy?.let { stringResource(it.titleRes) } ?: advisory.code,
                        style = MaterialTheme.typography.titleSmall,
                        color = contentColor,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = colors.onSurface.copy(alpha = 0.08f),
                    ) {
                        Text(
                            text = stringResource(advisory.category.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = stringResource(copy?.descriptionRes ?: R.string.threat_unknown_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )

                val technicalDetail = advisory.evidence?.let { "${advisory.code} · $it" } ?: advisory.code
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = technicalDetail,
                        style = MaterialTheme.typography.codeSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
