package io.github.rabehx.securify.feature.settings

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.theme.AppTheme
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun fossConfiguration_hidesGoogleServicesAndHandlesTogglesAndBack() {
        var backClicked = false
        var amoledChangedTo: Boolean? = null

        val uiState = SettingsUiState.Success(
            userData = UserData(themeMode = ThemeMode.DARK, amoledTheme = false),
            language = Language.SYSTEM,
        )

        composeRule.setContent {
            AppTheme(
                useDarkTheme = true,
                seedColor = UserData.DEFAULT_THEME_SEED_COLOR,
                useAmoledTheme = false,
            ) {
                CompositionLocalProvider(LocalBackdrop provides Backdrop.None) {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = { backClicked = true },
                        onAmoledThemeChange = { amoledChangedTo = it },
                        dynamicColorAvailable = true,
                        showGoogleServices = false,
                    )
                }
            }
        }

        val googleHeading = composeRule.activity.getString(R.string.settings_google)
        val amoledTitle = composeRule.activity.getString(R.string.amoled_theme)
        val backDesc = composeRule.activity.getString(R.string.back)

        composeRule.onNodeWithText(googleHeading).assertDoesNotExist()
        composeRule.onNodeWithText(amoledTitle).performScrollTo().performClick()
        assertEquals(true, amoledChangedTo)

        composeRule.onNodeWithContentDescription(backDesc).performClick()
        assertTrue(backClicked)
    }

    @Test
    fun playConfiguration_showsGoogleServicesAndPrivacyOptions() {
        var privacyOptionsClicked = false
        var analyticsChangedTo: Boolean? = null

        val uiState = SettingsUiState.Success(
            userData = UserData(analytics = false),
            language = Language.SYSTEM,
        )

        composeRule.setContent {
            AppTheme(
                useDarkTheme = false,
                seedColor = UserData.DEFAULT_THEME_SEED_COLOR,
                useAmoledTheme = false,
            ) {
                CompositionLocalProvider(LocalBackdrop provides Backdrop.None) {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = {},
                        onShowPrivacyOptions = { privacyOptionsClicked = true },
                        onAnalyticsChange = { analyticsChangedTo = it },
                        dynamicColorAvailable = true,
                        showGoogleServices = true,
                    )
                }
            }
        }

        val googleHeading = composeRule.activity.getString(R.string.settings_google)
        val analyticsTitle = composeRule.activity.getString(R.string.analytics)
        val privacyOptionsTitle = composeRule.activity.getString(R.string.ad_privacy_options)

        composeRule.onNodeWithText(googleHeading).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(analyticsTitle).performScrollTo().performClick()
        assertEquals(true, analyticsChangedTo)

        composeRule.onNodeWithText(privacyOptionsTitle).performScrollTo().performClick()
        assertTrue(privacyOptionsClicked)
    }
}
