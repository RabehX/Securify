package io.github.rabehx.securify.core.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import io.github.rabehx.securify.core.model.UserData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Reads and writes [UserData] in a DataStore file. DataStore is main-safe, so no dispatcher is needed. */
class UserPreferencesDataSource internal constructor(
    private val dataStore: DataStore<UserPreferences>,
) {
    val userData: Flow<UserData> = dataStore.data
        .catch { exception ->
            // A read error must not crash the app; fall back to the defaults.
            if (exception !is IOException) throw exception
            Log.e(TAG, "Cannot read user preferences", exception)
            emit(UserPreferences())
        }
        .map { it.toUserData() }

    suspend fun updateUserData(transform: (UserData) -> UserData) {
        try {
            dataStore.updateData { transform(it.toUserData()).toUserPreferences() }
        } catch (e: IOException) {
            Log.e(TAG, "Cannot save user preferences", e)
        }
    }

    private companion object {
        const val TAG = "UserPreferences"
    }
}
