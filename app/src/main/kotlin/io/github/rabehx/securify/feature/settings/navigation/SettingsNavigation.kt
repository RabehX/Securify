package io.github.rabehx.securify.feature.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.rabehx.securify.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute : NavKey

/** @param onShowPrivacyOptions opens the ad consent form, or null when the user's region doesn't need one. */
fun EntryProviderScope<NavKey>.settingsEntry(
    onBack: () -> Unit,
    onShowPrivacyOptions: (() -> Unit)?,
) {
    entry<SettingsRoute> {
        SettingsScreen(onBack = onBack, onShowPrivacyOptions = onShowPrivacyOptions)
    }
}
