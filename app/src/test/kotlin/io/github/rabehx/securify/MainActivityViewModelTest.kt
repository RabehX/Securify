@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.rabehx.securify

import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import io.github.rabehx.securify.testing.FakeUserDataRepository
import io.github.rabehx.securify.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainActivityViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    @Test
    fun `starts in Loading and eagerly resolves to Success without waiting for UI collection`() = runTest(testDispatcher) {
        val repository = FakeUserDataRepository(UserData(themeMode = ThemeMode.DARK))
        val viewModel = MainActivityViewModel(repository)

        assertEquals(MainActivityUiState.Loading, viewModel.uiState.value)
        assertTrue(viewModel.uiState.value.shouldKeepSplashScreen())

        runCurrent()

        assertEquals(
            MainActivityUiState.Success(UserData(themeMode = ThemeMode.DARK)),
            viewModel.uiState.value,
        )
        assertFalse(viewModel.uiState.value.shouldKeepSplashScreen())
    }
}
