package io.github.rabehx.securify.feature.settings.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.rabehx.securify.core.designsystem.component.BottomSheet
import io.github.rabehx.securify.core.designsystem.component.ListItem
import io.github.rabehx.securify.core.designsystem.component.SelectorItem

internal data class Choice<T>(
    val value: T,
    @param:StringRes val title: Int,
    @param:StringRes val description: Int? = null,
)

/** A settings row showing the current choice, which opens a bottom sheet to pick another. */
@Composable
internal fun <T> ChoicePreference(
    @StringRes title: Int,
    icon: ImageVector,
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val current = choices.firstOrNull { it.value == selected } ?: choices.first()

    ListItem(
        title = title,
        subtitle = stringResource(current.title),
        icon = icon,
        enabled = enabled,
        modifier = modifier,
        onClick = { showSheet = true },
    )

    if (showSheet) {
        BottomSheet(title = title, onDismissRequest = { showSheet = false }) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                choices.forEach { choice ->
                    SelectorItem(
                        label = choice.title,
                        description = choice.description,
                        selected = choice === current,
                        onClick = { onSelect(choice.value) },
                    )
                }
            }
        }
    }
}
