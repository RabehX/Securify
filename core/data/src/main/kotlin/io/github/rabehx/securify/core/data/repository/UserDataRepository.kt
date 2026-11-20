package io.github.rabehx.securify.core.data.repository

import io.github.rabehx.securify.core.datastore.UserPreferencesDataSource
import io.github.rabehx.securify.core.model.UserData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface UserDataRepository {
    /** The user's settings, emitted again on every change. */
    val userData: Flow<UserData>

    suspend fun updateUserData(transform: (UserData) -> UserData)
}

internal class DefaultUserDataRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserDataRepository {
    override val userData: Flow<UserData> = dataSource.userData

    override suspend fun updateUserData(transform: (UserData) -> UserData) =
        dataSource.updateUserData(transform)
}
