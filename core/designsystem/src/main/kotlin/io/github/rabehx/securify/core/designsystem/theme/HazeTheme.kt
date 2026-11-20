package io.github.rabehx.securify.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.LocalHazePerformanceMode
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.LocalHazeBlurStyle
import dev.chrisbanes.haze.blur.material3.Material3
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.LocalGlassStyle

@OptIn(ExperimentalHazeApi::class)
@Composable
internal fun ProvideHazeThemeDefaults(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalHazeBlurStyle provides HazeBlurStyle.Material3 {
            blurRadius(24.dp)
        },
        LocalGlassStyle provides GlassStyle.clear,
        LocalHazePerformanceMode provides HazePerformanceMode.Default,
    ) {
        content()
    }
}
