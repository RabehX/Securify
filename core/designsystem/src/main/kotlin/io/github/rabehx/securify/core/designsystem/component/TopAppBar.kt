package io.github.rabehx.securify.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.material3.Material3
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalHazeState

/** Title-less top bar that fades into the content scrolling underneath it. */
@Composable
fun TopAppBar(
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val hazeState = LocalHazeState.current
    // Both blur and glass use a progressive blur here; glass would distort the bar's icons.
    val blurred = hazeState != null && LocalBackdrop.current != Backdrop.None
    val background = MaterialTheme.colorScheme.background
    // With blur on, a lighter scrim is enough to keep the bar readable.
    val scrimBrush = remember(blurred, background) {
        val alphas = if (blurred) listOf(0.85f, 0.60f, 0.20f, 0f) else listOf(1f, 0.85f, 0.40f, 0f)
        Brush.verticalGradient(alphas.map { background.copy(alpha = it) })
    }
    val blurStyle = if (blurred) topBarBlurStyle() else null

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (blurStyle != null) {
                        Modifier.hazeBlur(input = HazeInput.Backdrop(hazeState), style = blurStyle)
                    } else {
                        Modifier
                    },
                )
                .background(scrimBrush),
        )
        androidx.compose.material3.TopAppBar(
            title = {},
            navigationIcon = navigationIcon,
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun topBarBlurStyle(): HazeBlurStyle = HazeBlurStyle.Material3 {
    blurRadius(24.dp)
    progressive(HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f))
}
