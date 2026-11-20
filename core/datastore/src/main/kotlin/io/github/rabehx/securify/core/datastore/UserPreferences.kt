@file:OptIn(ExperimentalSerializationApi::class)

package io.github.rabehx.securify.core.datastore

import io.github.rabehx.securify.core.model.BackdropEffect
import io.github.rabehx.securify.core.model.ThemeMode
import io.github.rabehx.securify.core.model.UserData
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

/**
 * On-disk form of [UserData]. Never reuse or renumber a [ProtoNumber], or existing settings
 * will be read back wrong.
 */
@Serializable
internal data class UserPreferences(
    // 2 is retired: it held the language, which AppCompat now keeps.
    // 3 is retired: it held the logcat export directory.
    @ProtoNumber(4) val dynamicColor: Boolean = false,
    @ProtoNumber(5) val themeMode: ThemeMode = ThemeMode.SYSTEM,
    @ProtoNumber(6) val themeSeedColor: Long = UserData.DEFAULT_THEME_SEED_COLOR,
    @ProtoNumber(7) val crashlytics: Boolean = false,
    @ProtoNumber(8) val analytics: Boolean = false,
    @ProtoNumber(9) val amoledTheme: Boolean = false,
    @ProtoNumber(10) val backdropEffect: BackdropEffect = BackdropEffect.BLUR,
)

internal fun UserPreferences.toUserData() = UserData(
    themeMode = themeMode,
    dynamicColor = dynamicColor,
    themeSeedColor = themeSeedColor,
    amoledTheme = amoledTheme,
    backdropEffect = backdropEffect,
    crashlytics = crashlytics,
    analytics = analytics,
)

internal fun UserData.toUserPreferences() = UserPreferences(
    dynamicColor = dynamicColor,
    themeMode = themeMode,
    themeSeedColor = themeSeedColor,
    crashlytics = crashlytics,
    analytics = analytics,
    amoledTheme = amoledTheme,
    backdropEffect = backdropEffect,
)
