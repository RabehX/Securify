package io.github.rabehx.securify.ui

import android.view.animation.PathInterpolator
import androidx.core.splashscreen.SplashScreenViewProvider

/** Material 3 "standard accelerate" easing: eases in, then leaves quickly. */
private val StandardAccelerate = PathInterpolator(0.3f, 0f, 1f, 1f)

/** Pause on the finished shield before leaving, so the last morph can be seen. */
private const val HOLD_MS = 150L
private const val ICON_FADE_MS = 150L
private const val SPLASH_FADE_MS = 250L

/**
 * Hands over from the splash screen to the app: once the animated icon has finished, the shield
 * fades out, then the splash fades to reveal the app.
 *
 * On Android 12+ the system draws the icon in its own surface, which ignores the background's
 * fade, so the icon has to fade first or it would float over the app. Animations follow the
 * system animation scale, so this is skipped when animations are off.
 */
internal fun playSplashExitAnimation(splash: SplashScreenViewProvider) {
    val iconEnd = splash.iconAnimationStartMillis + splash.iconAnimationDurationMillis
    val delay = (iconEnd - System.currentTimeMillis()).coerceAtLeast(0L) + HOLD_MS

    splash.iconView.animate()
        .setStartDelay(delay)
        .setDuration(ICON_FADE_MS)
        .setInterpolator(StandardAccelerate)
        .alpha(0f)
        .start()

    splash.view.animate()
        .setStartDelay(delay + ICON_FADE_MS)
        .setDuration(SPLASH_FADE_MS)
        .setInterpolator(StandardAccelerate)
        .alpha(0f)
        .withEndAction(splash::remove)
        .start()
}
