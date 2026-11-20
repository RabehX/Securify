package io.github.rabehx.securify.feature.home.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.rabehx.securify.feature.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavKey

fun EntryProviderScope<NavKey>.homeEntry(onOpenSettings: () -> Unit) {
    entry<HomeRoute> {
        HomeScreen(onOpenSettings = onOpenSettings)
    }
}
