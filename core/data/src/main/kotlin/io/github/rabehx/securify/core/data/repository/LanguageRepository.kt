package io.github.rabehx.securify.core.data.repository

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import io.github.rabehx.securify.core.model.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface LanguageRepository {
    /** The language the app is shown in. */
    val language: StateFlow<Language>

    /** Switches the app to [language]. Open activities are recreated to show it. */
    fun setLanguage(language: Language)

    /** Refreshes [language] from the system in case it was changed in Android Settings. */
    fun sync()
}

/**
 * Keeps the language in AppCompat's per-app locale, the single place Android reads it from.
 * Android 13+ stores it in the system; older versions store it through `autoStoreLocales`.
 */
@Singleton
internal class AppCompatLanguageRepository @Inject constructor() : LanguageRepository {

    // Read on first use, after AppCompat has restored the stored locale on older Android versions.
    private val state by lazy { MutableStateFlow(currentLanguage()) }

    override val language: StateFlow<Language> get() = state

    override fun sync() {
        state.value = currentLanguage()
    }

    override fun setLanguage(language: Language) {
        state.value = language
        AppCompatDelegate.setApplicationLocales(
            when (language) {
                Language.SYSTEM -> LocaleListCompat.getEmptyLocaleList()
                Language.ENGLISH -> LocaleListCompat.forLanguageTags("en")
                Language.ARABIC -> LocaleListCompat.forLanguageTags("ar")
            },
        )
    }

    private fun currentLanguage(): Language = when (AppCompatDelegate.getApplicationLocales()[0]?.language) {
        "en" -> Language.ENGLISH
        "ar" -> Language.ARABIC
        else -> Language.SYSTEM
    }
}
