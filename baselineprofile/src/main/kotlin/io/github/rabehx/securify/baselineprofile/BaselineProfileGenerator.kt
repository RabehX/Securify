package io.github.rabehx.securify.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Records which code the app runs, so it can be compiled ahead of time on install.
 *
 * Connect a phone (Android 13+, or rooted) and run `./gradlew :app:generateBaselineProfile`.
 * The result is written to `app/src/main/generated/baselineProfiles/`; commit it.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    /** Startup only; this part also feeds the Startup Profile, which orders the dex file. */
    @Test
    fun startup() = rule.collect(
        packageName = PACKAGE_NAME,
        includeInStartupProfile = true,
    ) {
        startAppAndWaitForHome()
    }

    /** Navigation after startup, kept out of the Startup Profile on purpose. */
    @Test
    fun navigation() = rule.collect(packageName = PACKAGE_NAME) {
        startAppAndWaitForHome()
        openSettingsAndGoBack()
    }
}
