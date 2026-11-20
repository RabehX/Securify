@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.rabehx.securify.feature.settings

import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.Language
import io.github.rabehx.securify.core.model.LegalDocument
import io.github.rabehx.securify.core.model.UserData
import io.github.rabehx.securify.testing.FakeLanguageRepository
import io.github.rabehx.securify.testing.FakeLegalDocumentRepository
import io.github.rabehx.securify.testing.FakeUserDataRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SettingsViewModelTest {

    private val userDataRepository = FakeUserDataRepository()
    private val languageRepository = FakeLanguageRepository()
    private val legalDocumentRepository = FakeLegalDocumentRepository()
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = SettingsViewModel(userDataRepository, languageRepository, legalDocumentRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state is loading until user data arrives`() = runTest {
        assertEquals(SettingsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `state shows the stored user data`() = runTest {
        // WhileSubscribed only shares while someone collects, like the screen does.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(SettingsUiState.Success(UserData(), Language.SYSTEM), viewModel.uiState.value)
    }

    @Test
    fun `setLanguage switches the app language`() = runTest {
        viewModel.setLanguage(Language.ARABIC)

        assertEquals(Language.ARABIC, languageRepository.language.value)
    }

    @Test
    fun `setBackdropEffect stores the effect`() = runTest {
        viewModel.setBackdropEffect(BackdropEffect.GLASS)

        assertEquals(BackdropEffect.GLASS, userDataRepository.userData.value.backdropEffect)
    }

    @Test
    fun `setThemeSeedColor also turns dynamic color off`() = runTest {
        userDataRepository.updateUserData { it.copy(dynamicColor = true) }

        viewModel.setThemeSeedColor(0xFF112233L)

        assertEquals(0xFF112233L, userDataRepository.userData.value.themeSeedColor)
        assertFalse(userDataRepository.userData.value.dynamicColor)
    }

    @Test
    fun `openLegalDocument transitions from Loading to Loaded and dismiss clears it`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val gate = CompletableDeferred<Unit>()
        legalDocumentRepository.gate = gate
        legalDocumentRepository.documents[LegalDocument.PRIVACY_POLICY] = "# Privacy"

        viewModel.openLegalDocument(LegalDocument.PRIVACY_POLICY)
        assertEquals(
            LegalDocumentSheetState(LegalDocument.PRIVACY_POLICY, LegalDocumentContent.Loading),
            (viewModel.uiState.value as SettingsUiState.Success).openLegalDocument,
        )

        gate.complete(Unit)
        assertEquals(
            LegalDocumentSheetState(LegalDocument.PRIVACY_POLICY, LegalDocumentContent.Loaded("# Privacy")),
            (viewModel.uiState.value as SettingsUiState.Success).openLegalDocument,
        )

        viewModel.dismissLegalDocument()
        assertNull((viewModel.uiState.value as SettingsUiState.Success).openLegalDocument)
    }

    @Test
    fun `openLegalDocument reports Failed when document cannot be loaded`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.openLegalDocument(LegalDocument.TERMS_OF_SERVICE)

        assertEquals(
            LegalDocumentSheetState(LegalDocument.TERMS_OF_SERVICE, LegalDocumentContent.Failed),
            (viewModel.uiState.value as SettingsUiState.Success).openLegalDocument,
        )
    }
}
