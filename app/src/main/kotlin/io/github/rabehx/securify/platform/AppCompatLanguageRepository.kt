package io.github.rabehx.securify.platform

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import io.github.rabehx.securify.core.data.repository.LanguageRepository
import io.github.rabehx.securify.core.model.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the language in AppCompat's per-app locale, the single place Android reads it from.
 * Android 13+ stores it in the system; older versions store it through `autoStoreLocales`.
 *
 * Lives in `:app` so `:core:data` does not pull `androidx.appcompat` into the data layer.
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
                Language.PORTUGUESE_BR -> LocaleListCompat.forLanguageTags("pt-BR")
            },
        )
    }

    private fun currentLanguage(): Language = when (AppCompatDelegate.getApplicationLocales()[0]?.language) {
        "en" -> Language.ENGLISH
        "ar" -> Language.ARABIC
        "pt" -> Language.PORTUGUESE_BR
        else -> Language.SYSTEM
    }
}
