package io.github.rabehx.securify.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.rabehx.securify.feature.home.navigation.HomeRoute
import io.github.rabehx.securify.feature.home.navigation.homeEntry
import io.github.rabehx.securify.feature.settings.navigation.SettingsRoute
import io.github.rabehx.securify.feature.settings.navigation.settingsEntry

/**
 * The app's navigation host. Features don't know about each other; this is where one
 * feature's navigation callback is connected to another feature's route.
 */
@Composable
fun SecurifyNavDisplay(onShowPrivacyOptions: (() -> Unit)?) {
    val backStack = rememberNavBackStack(HomeRoute)

    val motion = MaterialTheme.motionScheme
    val slideSpec = motion.defaultSpatialSpec<IntOffset>()
    val scaleSpec = motion.defaultSpatialSpec<Float>()
    val fadeSpec = motion.defaultEffectsSpec<Float>()

    val dir = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

    // Forward: the new screen slides in from the logical end while the old one drifts back and fades.
    val forward = ContentTransform(
        targetContentEnter = slideInHorizontally(slideSpec) { dir * it },
        initialContentExit = slideOutHorizontally(slideSpec) { -dir * it / 3 } + fadeOut(fadeSpec),
        sizeTransform = null,
    )
    // Back: the previous screen grows back in while the current one slides away and shrinks.
    val back = ContentTransform(
        targetContentEnter = slideInHorizontally(slideSpec) { -dir * it / 3 } + scaleIn(scaleSpec, initialScale = 0.9f),
        initialContentExit = slideOutHorizontally(slideSpec) { dir * it } + scaleOut(scaleSpec, targetScale = 0.75f),
        sizeTransform = null,
    )

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = { forward },
        popTransitionSpec = { back },
        predictivePopTransitionSpec = { back },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // Each screen gets its own ViewModels, cleared when it leaves the back stack.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            homeEntry(onOpenSettings = { if (backStack.lastOrNull() != SettingsRoute) backStack.add(SettingsRoute) })
            settingsEntry(
                onBack = { backStack.removeLastOrNull() },
                onShowPrivacyOptions = onShowPrivacyOptions,
            )
        },
    )
}
