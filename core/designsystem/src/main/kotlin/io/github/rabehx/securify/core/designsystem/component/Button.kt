package io.github.rabehx.securify.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.material3.Material3
import dev.chrisbanes.haze.glass.GlassReducedMotionPolicy
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.GlassTransformTarget
import dev.chrisbanes.haze.glass.LocalGlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.outline.AlertTriangle
import io.github.lyxnx.compose.ui.tablericons.outline.Check
import io.github.lyxnx.compose.ui.tablericons.outline.PlayerPlay
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalHazeState
import io.github.rabehx.securify.core.designsystem.backdrop.currentBackdrop
import io.github.rabehx.securify.core.designsystem.haptics.hapticClickable
import io.github.rabehx.securify.core.designsystem.haptics.rememberAppHaptics

/** Round icon button for top bars. */
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    @StringRes contentDescription: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isGlass = currentBackdrop == Backdrop.Glass
    val contentColor = MaterialTheme.colorScheme.onSurface

    // Glass animates its own press effect, so only scale the other styles.
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !isGlass) 0.88f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "iconButtonScale",
    )
    val containerColor = MaterialTheme.colorScheme.surfaceContainerLow

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .then(
                buttonBackground(
                    shape = CircleShape,
                    colorProvider = { containerColor },
                    active = enabled,
                    interactionSource = interactionSource,
                ),
            )
            .hapticClickable(
                interactionSource = interactionSource,
                indication = if (isGlass) null else ripple(),
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(contentDescription),
            tint = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
            modifier = Modifier.size(IconButtonDefaults.smallIconSize),
        )
    }
}

private enum class StateButtonContent { Label, Loading, Done }

/**
 * Large pill button for the main action. While [loading] or [completed] it collapses into a
 * circle showing a spinner or a check mark.
 */
@Composable
fun AppStateButton(
    onClick: () -> Unit,
    @StringRes label: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    completed: Boolean = false,
    isError: Boolean = false,
) {
    val haptics = rememberAppHaptics()
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isGlass = currentBackdrop == Backdrop.Glass
    val interactive = !loading && !completed
    val height = ButtonDefaults.LargeContainerHeight
    val labelText = stringResource(label)

    SideEffect(completed) {
        if (completed) haptics.confirm()
    }

    val containerColorState = animateColorAsState(
        targetValue = when {
            completed -> colors.primaryContainer
            isError && !loading -> colors.errorContainer
            else -> colors.tertiaryContainer
        },
        animationSpec = motion.defaultEffectsSpec(),
        label = "stateButtonContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            completed -> colors.onPrimaryContainer
            isError && !loading -> colors.onErrorContainer
            else -> colors.onTertiaryContainer
        },
        animationSpec = motion.defaultEffectsSpec(),
        label = "stateButtonContent",
    )

    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && interactive && !isGlass) 0.9f else 1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "stateButtonScale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .pointerHoverIcon(PointerIcon.Hand)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .shadow(
                elevation = when {
                    isGlass -> 0.dp
                    pressed -> 1.dp
                    completed -> 6.dp
                    loading -> 4.dp
                    else -> 3.dp
                },
                shape = CircleShape,
                clip = false,
            )
            .clip(CircleShape)
            .then(buttonBackground(CircleShape, { containerColorState.value }, interactive, interactionSource))
            .clickable(
                enabled = interactive,
                interactionSource = interactionSource,
                indication = if (isGlass) null else ripple(),
                role = Role.Button,
                onClick = {
                    haptics.confirm()
                    onClick()
                },
            )
            .semantics(mergeDescendants = true) {
                // Keep announcing the action while the label is replaced by an icon.
                if (!interactive) {
                    this.contentDescription = labelText
                    liveRegion = LiveRegionMode.Polite
                }
            },
    ) {
        val content = when {
            loading -> StateButtonContent.Loading
            completed -> StateButtonContent.Done
            else -> StateButtonContent.Label
        }
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            AnimatedContent(
                targetState = content,
                transitionSpec = {
                    val enter = fadeIn(motion.fastEffectsSpec()) +
                        scaleIn(motion.fastSpatialSpec(), initialScale = 0.75f)
                    val exit = fadeOut(motion.fastEffectsSpec()) +
                        scaleOut(motion.fastSpatialSpec(), targetScale = 0.75f)
                    (enter togetherWith exit).using(SizeTransform(clip = false) { _, _ -> motion.fastSpatialSpec() })
                },
                contentAlignment = Alignment.Center,
                label = "stateButtonContent",
            ) { state ->
                when (state) {
                    StateButtonContent.Label -> Row(
                        modifier = Modifier
                            .wrapContentWidth(align = Alignment.CenterHorizontally, unbounded = true)
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    StateButtonContent.Loading -> Box(Modifier.size(height), Alignment.Center) {
                        LoadingIndicator(modifier = Modifier.size(32.dp), color = contentColor)
                    }

                    StateButtonContent.Done -> Box(Modifier.size(height), Alignment.Center) {
                        Icon(
                            imageVector = TablerIcons.Outline.Check,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }
}

enum class StatusSeverity { Idle, Success, Error }

/** Small round button that shows the result of a check and re-runs it when tapped. */
@Composable
fun AppStatusIconButton(
    severity: StatusSeverity,
    onClick: () -> Unit,
    @StringRes contentDescription: Int,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    val haptics = rememberAppHaptics()
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme

    val icon: ImageVector
    val containerColor: Color
    val contentColor: Color
    when (severity) {
        StatusSeverity.Idle -> {
            icon = TablerIcons.Outline.PlayerPlay
            containerColor = colors.surfaceContainerHighest
            contentColor = colors.onSurfaceVariant
        }
        StatusSeverity.Success -> {
            icon = TablerIcons.Outline.Check
            containerColor = colors.primaryContainer.copy(alpha = 0.7f)
            contentColor = colors.onPrimaryContainer
        }
        StatusSeverity.Error -> {
            icon = TablerIcons.Outline.AlertTriangle
            containerColor = colors.errorContainer
            contentColor = colors.onErrorContainer
        }
    }

    Surface(
        onClick = {
            haptics.confirm()
            onClick()
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(32.dp),
        enabled = !loading,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = {
                (fadeIn(motion.fastEffectsSpec()) + scaleIn(motion.fastSpatialSpec(), initialScale = 0.5f))
                    .togetherWith(fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = 0.7f))
            },
            contentAlignment = Alignment.Center,
            label = "statusIcon",
        ) { isLoading ->
            Box(contentAlignment = Alignment.Center) {
                if (isLoading) {
                    LoadingIndicator(modifier = Modifier.size(18.dp), color = colors.primary)
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(contentDescription),
                        modifier = Modifier.size(if (severity == StatusSeverity.Idle) 14.dp else 16.dp),
                    )
                }
            }
        }
    }
}

/** Button fill that matches the current [Backdrop]: plain color, frosted blur or liquid glass. */
@Composable
private fun buttonBackground(
    shape: RoundedCornerShape,
    colorProvider: () -> Color,
    active: Boolean,
    interactionSource: MutableInteractionSource,
): Modifier {
    val hazeState = LocalHazeState.current ?: return Modifier.drawBehind { drawRect(colorProvider()) }
    return when (LocalBackdrop.current) {
        Backdrop.None -> Modifier.drawBehind { drawRect(colorProvider()) }

        Backdrop.Blur -> Modifier
            .hazeBlur(
                input = HazeInput.Backdrop(hazeState),
                style = HazeBlurStyle.Material3 { blurRadius(12.dp) },
                expandLayerBounds = false,
            )
            .drawBehind { drawRect(colorProvider().copy(alpha = 0.55f)) }

        Backdrop.Glass -> {
            val tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (active) 0.16f else 0.06f)
            val base = LocalGlassStyle.current
            val style = remember(base, shape, tint) { buttonGlassStyle(base, shape, tint) }
            Modifier.hazeGlass(
                input = HazeInput.Backdrop(hazeState),
                style = style,
                interactionSource = interactionSource,
                interactionTransformTarget = GlassTransformTarget.MaterialAndContent,
                interactionReducedMotionPolicy = GlassReducedMotionPolicy.System,
            )
        }
    }
}

private fun buttonGlassStyle(base: GlassStyle, shape: RoundedCornerShape, tint: Color): GlassStyle =
    base then GlassStyle {
        this.shape(shape)
        tint(tint)
        hovered {
            lightingIntensity(0.35f)
            refractionMultiplier(1.02f)
        }
        focused {
            lightingIntensity(0.5f)
            whitePointDelta(0.03f)
        }
        pressed {
            lightingIntensity(0.9f)
            refractionMultiplier(1.08f)
            scale(0.98f)
        }
    }
