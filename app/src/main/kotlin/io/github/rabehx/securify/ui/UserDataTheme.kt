package io.github.rabehx.securify.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData

// Turns the stored settings into the values the design system's theme expects.

@Composable
internal fun UserData.isDarkTheme(): Boolean = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

internal fun BackdropEffect.toBackdrop(): Backdrop = when (this) {
    BackdropEffect.DISABLED -> Backdrop.None
    BackdropEffect.BLUR -> Backdrop.Blur
    BackdropEffect.GLASS -> Backdrop.Glass
}
