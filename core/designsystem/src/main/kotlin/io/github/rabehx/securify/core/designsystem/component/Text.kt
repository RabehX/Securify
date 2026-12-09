package io.github.rabehx.securify.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun ToolbarTitle(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
) = Text(
    text = stringResource(title),
    style = MaterialTheme.typography.headlineLargeEmphasized,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier.semantics { heading() },
)

@Composable
fun SectionTitle(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
) = Text(
    text = stringResource(title),
    style = MaterialTheme.typography.titleSmallEmphasized,
    color = MaterialTheme.colorScheme.primary,
    modifier = modifier
        .fillMaxWidth()
        .padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
        .semantics { heading() },
)

/** Single-line text that shrinks (down to [minScale] of its size) instead of being cut off. */
@Composable
fun AdaptiveHeadline(
    @StringRes text: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    minScale: Float = 0.6f,
) {
    BasicText(
        text = stringResource(text),
        modifier = modifier,
        style = style.copy(color = color),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(
            minFontSize = style.fontSize * minScale,
            maxFontSize = style.fontSize,
        ),
    )
}
