package io.github.rabehx.securify.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/** Receives the rows of a [SegmentedList]; add each one with [item], like in a lazy list. */
class SegmentedListScope internal constructor() {
    internal val items = mutableListOf<@Composable () -> Unit>()

    fun item(content: @Composable () -> Unit) {
        items += content
    }
}

/** The shape of the [SegmentedList] row being composed, so rows don't need to know their position. */
private val LocalSegmentShapes = compositionLocalOf<ListItemShapes?> { null }

/**
 * Groups list items with the small gap used between segments. Each row is rounded by its
 * position, so rows can be added conditionally without counting them.
 */
@Composable
fun SegmentedList(
    modifier: Modifier = Modifier,
    content: SegmentedListScope.() -> Unit,
) {
    val items = SegmentedListScope().apply(content).items
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        items.forEachIndexed { index, item ->
            CompositionLocalProvider(
                LocalSegmentShapes provides ListItemDefaults.segmentedShapes(index = index, count = items.size),
                content = item,
            )
        }
    }
}

@Composable
private fun segmentShapes(): ListItemShapes = LocalSegmentShapes.current ?: ListItemDefaults.shapes()

@Composable
fun ListItem(
    @StringRes title: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shapes: ListItemShapes = segmentShapes(),
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        leadingContent = icon?.let { { Icon(imageVector = it, contentDescription = null) } },
        trailingContent = trailingContent,
        supportingContent = subtitle?.let { { ListItemSubtitle(it) } },
        verticalAlignment = Alignment.CenterVertically,
        colors = listItemColors(),
        content = { ListItemTitle(title) },
    )
}

@Composable
fun SwitchListItem(
    @StringRes title: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    shapes: ListItemShapes = segmentShapes(),
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    SegmentedListItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = shapes,
        modifier = modifier
            .fillMaxWidth()
            .semantics { role = Role.Switch },
        enabled = enabled,
        leadingContent = icon?.let { { Icon(imageVector = it, contentDescription = null) } },
        trailingContent = { AppSwitch(checked = checked, onCheckedChange = null, enabled = enabled) },
        supportingContent = subtitle?.let { { ListItemSubtitle(it) } },
        verticalAlignment = Alignment.CenterVertically,
        colors = listItemColors(),
        content = { ListItemTitle(title) },
    )
}

@Composable
private fun ListItemTitle(@StringRes title: Int) {
    Text(text = stringResource(title), style = MaterialTheme.typography.bodyLargeEmphasized)
}

@Composable
private fun ListItemSubtitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun listItemColors(): ListItemColors = ListItemDefaults.segmentedColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
)
