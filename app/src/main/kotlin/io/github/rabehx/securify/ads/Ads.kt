package io.github.rabehx.securify.ads

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.StateFlow

/**
 * Ads and the consent they need. Only the play flavor implements this; foss builds have no
 * implementation at all, so nothing ad-related runs or renders there.
 */
interface Ads {
    /** True when the user's region requires a way to change their ad consent later. */
    val isPrivacyOptionsRequired: StateFlow<Boolean>

    /** Asks for consent if needed, then starts the ad SDK. Call from the launcher activity. */
    fun start(activity: Activity)

    /** Opens the consent form so the user can change their choice. */
    fun showPrivacyOptions(activity: Activity)

    /** A native ad card, or nothing when there is no ad. [onLoaded] reports whether one is shown. */
    @Composable
    fun NativeAd(modifier: Modifier = Modifier, onLoaded: (Boolean) -> Unit = {})
}

/** The current build's [Ads], or null in builds without ads. */
val LocalAds = staticCompositionLocalOf<Ads?> { null }
