package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.securify.core.model.Language
import kotlinx.coroutines.flow.StateFlow

/**
 * Contract for reading and switching the app's active locale.
 *
 * Implemented in `:app` against AppCompat's per-app locale API so `:core:data`
 * stays free of UI-framework dependencies.
 */
interface LanguageRepository {
    /** The language the app is shown in. */
    val language: StateFlow<Language>

    /** Switches the app to [language]. Open activities are recreated to show it. */
    fun setLanguage(language: Language)

    /** Refreshes [language] from the system in case it was changed in Android Settings. */
    fun sync()
}
