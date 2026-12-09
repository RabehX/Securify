package io.github.rabehx.securify.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.rabehx.securify.core.data.repository.LanguageRepository
import io.github.rabehx.securify.core.data.repository.LegalDocumentRepository
import io.github.rabehx.securify.core.data.repository.UserDataRepository
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.LegalDocument
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val languageRepository: LanguageRepository,
    private val legalDocumentRepository: LegalDocumentRepository,
) : ViewModel() {

    private val openLegalDocument = MutableStateFlow<LegalDocumentSheetState?>(null)
    private var legalDocumentJob: Job? = null

    init {
        languageRepository.sync()
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        userDataRepository.userData,
        languageRepository.language,
        openLegalDocument,
        SettingsUiState::Success,
    )
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState.Loading,
        )

    fun syncLanguage() = languageRepository.sync()

    fun setLanguage(language: Language) = languageRepository.setLanguage(language)

    fun setThemeMode(themeMode: ThemeMode) = update { it.copy(themeMode = themeMode) }

    /** Picking a color only makes sense with dynamic color off, so this turns it off too. */
    fun setThemeSeedColor(seedColor: Long) = update { it.copy(themeSeedColor = seedColor, dynamicColor = false) }

    fun setDynamicColor(enabled: Boolean) = update { it.copy(dynamicColor = enabled) }

    fun setAmoledTheme(enabled: Boolean) = update { it.copy(amoledTheme = enabled) }

    fun setBackdropEffect(effect: BackdropEffect) = update { it.copy(backdropEffect = effect) }

    fun setCrashlytics(enabled: Boolean) = update { it.copy(crashlytics = enabled) }

    fun setAnalytics(enabled: Boolean) = update { it.copy(analytics = enabled) }

    fun openLegalDocument(document: LegalDocument) {
        legalDocumentJob?.cancel()
        openLegalDocument.value = LegalDocumentSheetState(document, LegalDocumentContent.Loading)
        legalDocumentJob = viewModelScope.launch {
            val markdown = legalDocumentRepository.load(document)
            openLegalDocument.value = LegalDocumentSheetState(
                document = document,
                content = if (markdown != null) LegalDocumentContent.Loaded(markdown) else LegalDocumentContent.Failed,
            )
        }
    }

    fun dismissLegalDocument() {
        legalDocumentJob?.cancel()
        openLegalDocument.value = null
    }

    private fun update(transform: (UserData) -> UserData) {
        viewModelScope.launch { userDataRepository.updateUserData(transform) }
    }
}

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Success(
        val userData: UserData,
        val language: Language,
        val openLegalDocument: LegalDocumentSheetState? = null,
    ) : SettingsUiState
}

data class LegalDocumentSheetState(
    val document: LegalDocument,
    val content: LegalDocumentContent,
)

sealed interface LegalDocumentContent {
    data object Loading : LegalDocumentContent
    data class Loaded(val markdown: String) : LegalDocumentContent
    data object Failed : LegalDocumentContent
}
