package io.github.rabehx.securify.core.designsystem.backdrop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import dev.chrisbanes.haze.HazeState

/** How translucent surfaces (top bar, sheets, buttons) render the content behind them. */
enum class Backdrop {
    None,
    Blur,
    Glass,
}

val LocalBackdrop = compositionLocalOf { Backdrop.Blur }

/** The content that backdrop effects sample from. Provided by `AppScaffold`. */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/** The effect to draw right now: always [Backdrop.None] when there is nothing to sample. */
internal val currentBackdrop: Backdrop
    @Composable get() = if (LocalHazeState.current == null) Backdrop.None else LocalBackdrop.current
