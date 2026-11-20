package io.github.rabehx.securify.core.datastore

import androidx.datastore.core.DataStoreFactory
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UserPreferencesDataSourceTest {

    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder.builder().assureDeletion().build()

    private fun TestScope.createDataSource() = UserPreferencesDataSource(
        DataStoreFactory.create(
            serializer = UserPreferencesSerializer,
            scope = backgroundScope,
            produceFile = { tmpFolder.newFile("user_preferences_test.pb") },
        ),
    )

    @Test
    fun `a fresh store emits default user data`() = runTest {
        assertEquals(UserData(), createDataSource().userData.first())
    }

    @Test
    fun `updates are persisted and emitted`() = runTest {
        val dataSource = createDataSource()

        dataSource.updateUserData { it.copy(themeMode = ThemeMode.DARK, backdropEffect = BackdropEffect.GLASS) }

        val userData = dataSource.userData.first()
        assertEquals(ThemeMode.DARK, userData.themeMode)
        assertEquals(BackdropEffect.GLASS, userData.backdropEffect)
    }
}
