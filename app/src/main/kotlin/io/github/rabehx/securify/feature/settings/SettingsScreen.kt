package io.github.rabehx.securify.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lyxnx.compose.ui.tablericons.TablerIcons
import io.github.lyxnx.compose.ui.tablericons.automirrored.outline.ArrowLeft
import io.github.lyxnx.compose.ui.tablericons.outline.BrandGithub
import io.github.lyxnx.compose.ui.tablericons.outline.BrandTelegram
import io.github.lyxnx.compose.ui.tablericons.outline.Bug
import io.github.lyxnx.compose.ui.tablericons.outline.ChartBar
import io.github.lyxnx.compose.ui.tablericons.outline.ColorFilter
import io.github.lyxnx.compose.ui.tablericons.outline.Contrast
import io.github.lyxnx.compose.ui.tablericons.outline.Cookie
import io.github.lyxnx.compose.ui.tablericons.outline.ExternalLink
import io.github.lyxnx.compose.ui.tablericons.outline.FileText
import io.github.lyxnx.compose.ui.tablericons.outline.Palette
import io.github.lyxnx.compose.ui.tablericons.outline.ShieldLock
import io.github.lyxnx.compose.ui.tablericons.outline.Sparkles
import io.github.lyxnx.compose.ui.tablericons.outline.SunMoon
import io.github.rabehx.securify.BuildConfig
import io.github.rabehx.securify.R
import io.github.rabehx.securify.ads.Ads
import io.github.rabehx.securify.ads.LocalAds
import io.github.rabehx.securify.core.designsystem.component.AppIconButton
import io.github.rabehx.securify.core.designsystem.component.AppScaffold
import io.github.rabehx.securify.core.designsystem.component.ListItem
import io.github.rabehx.securify.core.designsystem.component.SectionTitle
import io.github.rabehx.securify.core.designsystem.component.SegmentedList
import io.github.rabehx.securify.core.designsystem.component.SwitchListItem
import io.github.rabehx.securify.core.designsystem.component.TopAppBar
import io.github.rabehx.securify.core.designsystem.theme.isDynamicColorSupported
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.LegalDocument
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import io.github.rabehx.securify.feature.settings.component.Choice
import io.github.rabehx.securify.feature.settings.component.ChoicePreference
import io.github.rabehx.securify.feature.settings.component.LegalDocumentSheet
import io.github.rabehx.securify.ui.isDarkTheme
import io.github.lyxnx.compose.ui.tablericons.outline.Language as LanguageIcon

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onShowPrivacyOptions: (() -> Unit)?,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.syncLanguage()
        onPauseOrDispose {}
    }

    SettingsScreen(
        uiState = uiState,
        onBack = onBack,
        onShowPrivacyOptions = onShowPrivacyOptions,
        onLanguageChange = viewModel::setLanguage,
        onDynamicColorChange = viewModel::setDynamicColor,
        onThemeSeedColorChange = viewModel::setThemeSeedColor,
        onThemeModeChange = viewModel::setThemeMode,
        onAmoledThemeChange = viewModel::setAmoledTheme,
        onBackdropEffectChange = viewModel::setBackdropEffect,
        onCrashlyticsChange = viewModel::setCrashlytics,
        onAnalyticsChange = viewModel::setAnalytics,
        onOpenLegalDocument = viewModel::openLegalDocument,
        onDismissLegalDocument = viewModel::dismissLegalDocument,
    )
}

/** @param onShowPrivacyOptions opens the ad consent form, or null to hide that row. */
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onShowPrivacyOptions: (() -> Unit)? = null,
    onLanguageChange: (Language) -> Unit = {},
    onDynamicColorChange: (Boolean) -> Unit = {},
    onThemeSeedColorChange: (Long) -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onAmoledThemeChange: (Boolean) -> Unit = {},
    onBackdropEffectChange: (BackdropEffect) -> Unit = {},
    onCrashlyticsChange: (Boolean) -> Unit = {},
    onAnalyticsChange: (Boolean) -> Unit = {},
    onOpenLegalDocument: (LegalDocument) -> Unit = {},
    onDismissLegalDocument: () -> Unit = {},
    dynamicColorAvailable: Boolean = isDynamicColorSupported(),
    showGoogleServices: Boolean = BuildConfig.IS_PLAY_STORE,
) {
    AppScaffold(
        title = R.string.settings,
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    AppIconButton(
                        onClick = onBack,
                        icon = TablerIcons.AutoMirrored.Outline.ArrowLeft,
                        contentDescription = R.string.back,
                    )
                },
            )
        },
    ) {
        if (uiState is SettingsUiState.Success) {
            val userData = uiState.userData
            GeneralSection(uiState.language, onLanguageChange)
            LocalAds.current?.let { AdSection(it) }
            AppearanceSection(
                userData = userData,
                dynamicColorAvailable = dynamicColorAvailable,
                onDynamicColorChange = onDynamicColorChange,
                onThemeSeedColorChange = onThemeSeedColorChange,
                onThemeModeChange = onThemeModeChange,
                onAmoledThemeChange = onAmoledThemeChange,
                onBackdropEffectChange = onBackdropEffectChange,
            )
            // Crashlytics and Analytics only exist in the play flavor.
            if (showGoogleServices) {
                GoogleServicesSection(userData, onCrashlyticsChange, onAnalyticsChange)
            }
            LegalSection(onOpenLegalDocument, onShowPrivacyOptions)
            AboutSection()
            uiState.openLegalDocument?.let { sheetState ->
                LegalDocumentSheet(
                    state = sheetState,
                    onDismissRequest = onDismissLegalDocument,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GeneralSection(language: Language, onLanguageChange: (Language) -> Unit) {
    SectionTitle(R.string.settings_general)
    SegmentedList {
        item {
            ChoicePreference(
                title = R.string.language,
                icon = TablerIcons.Outline.LanguageIcon,
                choices = languageChoices,
                selected = language,
                onSelect = onLanguageChange,
            )
        }
    }
}

/** A native ad, with a section title once the ad has loaded. */
@Composable
private fun AdSection(ads: Ads) {
    var isAdLoaded by remember { mutableStateOf(false) }
    if (isAdLoaded) SectionTitle(R.string.settings_ads)
    ads.NativeAd(modifier = Modifier.padding(bottom = 8.dp), onLoaded = { isAdLoaded = it })
}

@Composable
private fun AppearanceSection(
    userData: UserData,
    dynamicColorAvailable: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    onThemeSeedColorChange: (Long) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAmoledThemeChange: (Boolean) -> Unit,
    onBackdropEffectChange: (BackdropEffect) -> Unit,
) {
    val useDynamicColor = userData.dynamicColor && dynamicColorAvailable

    SectionTitle(R.string.settings_appearance)
    SegmentedList {
        // Dynamic color only exists on Android 12+.
        if (dynamicColorAvailable) {
            item {
                SwitchListItem(
                    title = R.string.dynamic_color,
                    subtitle = stringResource(R.string.dynamic_color_desc),
                    icon = TablerIcons.Outline.ColorFilter,
                    checked = useDynamicColor,
                    onCheckedChange = onDynamicColorChange,
                )
            }
        }
        item {
            ChoicePreference(
                title = R.string.theme_color,
                icon = TablerIcons.Outline.Palette,
                choices = themeColorChoices,
                selected = userData.themeSeedColor,
                onSelect = onThemeSeedColorChange,
                enabled = !useDynamicColor,
            )
        }
        item {
            ChoicePreference(
                title = R.string.theme,
                icon = TablerIcons.Outline.SunMoon,
                choices = themeChoices,
                selected = userData.themeMode,
                onSelect = onThemeModeChange,
            )
        }
        item {
            SwitchListItem(
                title = R.string.amoled_theme,
                subtitle = stringResource(R.string.amoled_theme_desc),
                icon = TablerIcons.Outline.Contrast,
                checked = userData.amoledTheme,
                onCheckedChange = onAmoledThemeChange,
                enabled = userData.isDarkTheme(),
            )
        }
        item {
            ChoicePreference(
                title = R.string.backdrop_effect,
                icon = TablerIcons.Outline.Sparkles,
                choices = backdropChoices,
                selected = userData.backdropEffect,
                onSelect = onBackdropEffectChange,
            )
        }
    }
}

@Composable
private fun GoogleServicesSection(
    userData: UserData,
    onCrashlyticsChange: (Boolean) -> Unit,
    onAnalyticsChange: (Boolean) -> Unit,
) {
    SectionTitle(R.string.settings_google)
    SegmentedList {
        item {
            SwitchListItem(
                title = R.string.crashlytics,
                subtitle = stringResource(R.string.crashlytics_desc),
                icon = TablerIcons.Outline.Bug,
                checked = userData.crashlytics,
                onCheckedChange = onCrashlyticsChange,
            )
        }
        item {
            SwitchListItem(
                title = R.string.analytics,
                subtitle = stringResource(R.string.analytics_desc),
                icon = TablerIcons.Outline.ChartBar,
                checked = userData.analytics,
                onCheckedChange = onAnalyticsChange,
            )
        }
    }
}

@Composable
private fun LegalSection(
    onOpenLegalDocument: (LegalDocument) -> Unit,
    onShowPrivacyOptions: (() -> Unit)?,
) {
    SectionTitle(R.string.settings_legal)
    SegmentedList {
        item {
            ListItem(
                title = R.string.privacy_policy,
                icon = TablerIcons.Outline.ShieldLock,
                onClick = { onOpenLegalDocument(LegalDocument.PRIVACY_POLICY) },
            )
        }
        item {
            ListItem(
                title = R.string.terms_of_service,
                icon = TablerIcons.Outline.FileText,
                onClick = { onOpenLegalDocument(LegalDocument.TERMS_OF_SERVICE) },
            )
        }
        if (onShowPrivacyOptions != null) {
            item {
                ListItem(
                    title = R.string.ad_privacy_options,
                    subtitle = stringResource(R.string.ad_privacy_options_desc),
                    icon = TablerIcons.Outline.Cookie,
                    onClick = onShowPrivacyOptions,
                )
            }
        }
    }
}

@Composable
private fun AboutSection() {
    SectionTitle(R.string.settings_about)
    SegmentedList {
        item { LinkItem(R.string.github, R.string.developer_github_url, TablerIcons.Outline.BrandGithub) }
        item { LinkItem(R.string.telegram, R.string.developer_telegram_url, TablerIcons.Outline.BrandTelegram) }
    }
}

@Composable
private fun LinkItem(@StringRes title: Int, @StringRes url: Int, icon: ImageVector) {
    val uriHandler = LocalUriHandler.current
    val link = stringResource(url)
    ListItem(
        title = title,
        subtitle = link,
        icon = icon,
        trailingContent = { Icon(imageVector = TablerIcons.Outline.ExternalLink, contentDescription = null) },
        onClick = { runCatching { uriHandler.openUri(link) } },
    )
}

private val languageChoices = listOf(
    Choice(Language.SYSTEM, R.string.system_default),
    Choice(Language.ENGLISH, R.string.en),
    Choice(Language.ARABIC, R.string.ar),
    Choice(Language.PORTUGUESE_BR, R.string.pt_br),
)

private val themeChoices = listOf(
    Choice(ThemeMode.SYSTEM, R.string.system_default),
    Choice(ThemeMode.LIGHT, R.string.light),
    Choice(ThemeMode.DARK, R.string.dark),
)

private val themeColorChoices = listOf(
    Choice(UserData.DEFAULT_THEME_SEED_COLOR, R.string.theme_color_transformative_teal),
    Choice(0xFFE3268EL, R.string.theme_color_electric_fuchsia),
    Choice(0xFF8FB3D9L, R.string.theme_color_blue_aura),
    Choice(0xFFD4943AL, R.string.theme_color_amber_haze),
    Choice(0xFF5FD3A8L, R.string.theme_color_jelly_mint),
    Choice(0xFF8A4FD8L, R.string.theme_color_fresh_purple),
    Choice(0xFF9BD44AL, R.string.theme_color_green_glow),
    Choice(0xFF7B4F3AL, R.string.theme_color_cocoa_powder),
)

private val backdropChoices = listOf(
    Choice(BackdropEffect.DISABLED, R.string.backdrop_effect_none, R.string.backdrop_effect_none_desc),
    Choice(BackdropEffect.BLUR, R.string.backdrop_effect_blur, R.string.backdrop_effect_blur_desc),
    Choice(BackdropEffect.GLASS, R.string.backdrop_effect_glass, R.string.backdrop_effect_glass_desc),
)
