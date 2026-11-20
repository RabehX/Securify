package io.github.rabehx.securify.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

/** Both flavors share one application ID. */
internal const val PACKAGE_NAME = "io.github.rabehx.securify"

private const val TIMEOUT_MS = 5_000L

// User journeys shared by the profile generator and the benchmarks, so both measure the same code.
// Elements are found by their content descriptions, so run on a device set to English.

/** Cold-starts the app and waits until the home screen is drawn. */
internal fun MacrobenchmarkScope.startAppAndWaitForHome() {
    pressHome()
    startActivityAndWait()
    device.wait(Until.hasObject(By.desc("Settings")), TIMEOUT_MS)
}

/** Opens Settings, waits for it to show, and goes back to the home screen. */
internal fun MacrobenchmarkScope.openSettingsAndGoBack() {
    device.findObject(By.desc("Settings"))?.click() ?: return
    device.wait(Until.hasObject(By.desc("Back")), TIMEOUT_MS)
    device.pressBack()
    device.wait(Until.hasObject(By.desc("Settings")), TIMEOUT_MS)
}
