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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.AlertTriangle
import io.github.lyxnx.compose.ui.tablericons.outline.Check
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.component.BottomSheet
import io.github.rabehx.securify.core.designsystem.theme.codeMedium
import io.github.rabehx.securify.core.designsystem.theme.codeSmall
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain

/** Explains a security domain and lists what its last scan found. */
@Composable
fun DomainDetailsSheet(
    domain: SecurityDomain,
    report: ScanReport?,
    onDismissRequest: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val threats = report?.threats.orEmpty()

    BottomSheet(title = domain.titleRes, onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(domain.descriptionRes),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            )

            if (threats.isEmpty()) {
                VerdictSurface(VerdictTone.Good) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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

            threats.forEach { threat ->
                VerdictSurface(VerdictTone.Bad) {
                    Row {
                        Icon(
                            imageVector = TablerIcons.Outline.AlertTriangle,
                            contentDescription = null,
                            tint = colors.onErrorContainer,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 2.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = threat.code,
                                style = MaterialTheme.typography.codeMedium,
                                color = colors.onErrorContainer,
                            )
                            threat.evidence?.let { evidence ->
                                Text(
                                    text = evidence,
                                    style = MaterialTheme.typography.codeSmall,
                                    color = colors.onErrorContainer.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
