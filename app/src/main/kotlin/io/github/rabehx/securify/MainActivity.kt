package io.github.rabehx.securify

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.rabehx.securify.ads.Ads
import io.github.rabehx.securify.ads.LocalAds
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.theme.AppTheme
import io.github.rabehx.securify.core.designsystem.theme.isDynamicColorSupported
import io.github.rabehx.securify.navigation.SecurifyNavDisplay
import io.github.rabehx.securify.ui.isDarkTheme
import io.github.rabehx.securify.ui.playSplashExitAnimation
import io.github.rabehx.securify.ui.toBackdrop
import java.util.Optional
import javax.inject.Inject
import kotlin.jvm.optionals.getOrNull

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    /** Present only in the play flavor. */
    @Inject
    lateinit var optionalAds: Optional<Ads>

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate, which swaps the launch theme for the app theme.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Keep the splash up until the settings that pick the theme have loaded.
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value is MainActivityUiState.Loading }
        splashScreen.setOnExitAnimationListener(::playSplashExitAnimation)

        val ads = optionalAds.getOrNull()
        ads?.start(this)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            // The splash screen stays up while loading, so nothing needs to be drawn yet.
            val userData = when (val state = uiState) {
                MainActivityUiState.Loading -> return@setContent
                is MainActivityUiState.Success -> state.userData
            }
            val darkTheme = userData.isDarkTheme()
            SideEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
            }
            val privacyOptionsRequired = ads?.isPrivacyOptionsRequired?.collectAsStateWithLifecycle()?.value == true

            CompositionLocalProvider(
                LocalBackdrop provides userData.backdropEffect.toBackdrop(),
                LocalAds provides ads,
            ) {
                AppTheme(
                    useDarkTheme = darkTheme,
                    useDynamicColor = userData.dynamicColor && isDynamicColorSupported(),
                    seedColor = userData.themeSeedColor,
                    useAmoledTheme = userData.amoledTheme && darkTheme,
                ) {
                    SecurifyNavDisplay(
                        // The consent form needs this Activity, so it is opened here and not in a ViewModel.
                        onShowPrivacyOptions = if (ads != null && privacyOptionsRequired) {
                            { ads.showPrivacyOptions(this) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    private companion object {
        const val LIGHT_SCRIM = 0xe6ffffff.toInt()
        const val DARK_SCRIM = 0x801b1b1b.toInt()
    }
}
