package io.github.rabehx.securify.core.model

/** The user's app settings. The app language is not here: Android keeps it per app. */
data class UserData(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val themeSeedColor: Long = DEFAULT_THEME_SEED_COLOR,
    val amoledTheme: Boolean = false,
    val backdropEffect: BackdropEffect = BackdropEffect.BLUR,
    val crashlytics: Boolean = false,
    val analytics: Boolean = false,
) {
    companion object {
        const val DEFAULT_THEME_SEED_COLOR: Long = 0xFF1F6F78L
    }
}

enum class Language {
    SYSTEM,
    ENGLISH,
    ARABIC,
    PORTUGUESE_BR,
}

// The enums below are stored by position, so only ever add new entries at the end.

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/** How translucent surfaces render the content behind them. */
enum class BackdropEffect {
    DISABLED,
    BLUR,
    GLASS,
}
