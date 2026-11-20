package io.github.rabehx.securify.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.Check
import io.github.lyxnx.compose.ui.tablericons.outline.X
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.haptics.rememberAppHaptics

/** Switch with a check or cross in its thumb. */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = Switch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    modifier = modifier,
    thumbContent = {
        Icon(
            imageVector = if (checked) TablerIcons.Outline.Check else TablerIcons.Outline.X,
            contentDescription = null,
            modifier = Modifier.size(SwitchDefaults.IconSize),
        )
    },
    enabled = enabled,
    colors = SwitchDefaults.colors(checkedIconColor = MaterialTheme.colorScheme.primary),
)

/** One option in a single-choice list, such as the theme picker. */
@Composable
fun SelectorItem(
    @StringRes label: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes description: Int? = null,
) {
    val haptics = rememberAppHaptics()
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val shape = MaterialTheme.shapes.largeIncreased
    // Over a blurred or glass sheet, translucent fills look better than solid containers.
    val translucent = LocalBackdrop.current != Backdrop.None

    val containerColorState = animateColorAsState(
        targetValue = when {
            selected && translucent -> colors.primary.copy(alpha = 0.18f)
            selected -> colors.primaryContainer
            translucent -> colors.onSurface.copy(alpha = 0.05f)
            else -> colors.surfaceContainer
        },
        animationSpec = motion.fastEffectsSpec(),
        label = "selectorContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !selected -> colors.onSurface
            translucent -> colors.primary
            else -> colors.onPrimaryContainer
        },
        animationSpec = motion.fastEffectsSpec(),
        label = "selectorContent",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .drawBehind { drawRect(containerColorState.value) }
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = {
                    haptics.click()
                    onClick()
                },
            )
            .padding(horizontal = 24.dp, vertical = if (description != null) 14.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(label),
                style = if (selected) {
                    MaterialTheme.typography.titleMediumEmphasized
                } else {
                    MaterialTheme.typography.titleMedium
                },
                color = contentColor,
            )
            if (description != null) {
                Text(
                    text = stringResource(description),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.8f),
                )
            }
        }

        AnimatedVisibility(
            visible = selected,
            enter = scaleIn(motion.fastSpatialSpec(), initialScale = 0.8f) + fadeIn(motion.fastEffectsSpec()),
            exit = scaleOut(motion.fastSpatialSpec(), targetScale = 0.8f) + fadeOut(motion.fastEffectsSpec()),
        ) {
            Icon(
                imageVector = TablerIcons.Outline.Check,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}
