package io.github.rabehx.securify.core.datastore

import androidx.datastore.core.CorruptionException
import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class UserPreferencesSerializerTest {

    @Test
    fun `default preferences map to default user data`() {
        assertEquals(UserData(), UserPreferencesSerializer.defaultValue.toUserData())
    }

    @Test
    fun `preferences survive a write and read`() = runTest {
        val original = UserPreferences(
            dynamicColor = true,
            themeMode = ThemeMode.DARK,
            themeSeedColor = 0xFF123456L,
            crashlytics = true,
            analytics = true,
            amoledTheme = true,
            backdropEffect = BackdropEffect.GLASS,
        )

        val output = ByteArrayOutputStream()
        UserPreferencesSerializer.writeTo(original, output)
        val restored = UserPreferencesSerializer.readFrom(ByteArrayInputStream(output.toByteArray()))

        assertEquals(original, restored)
    }

    @Test(expected = CorruptionException::class)
    fun `unreadable bytes throw CorruptionException`() = runTest {
        val garbage = byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte())
        UserPreferencesSerializer.readFrom(ByteArrayInputStream(garbage))
    }
}
