plugins {
    alias(libs.plugins.self.android.test)
    alias(libs.plugins.baselineprofile)
}

// The foss and play flavors come from the self.android.test convention plugin.

android {
    namespace = "io.github.rabehx.securify.baselineprofile"

    defaultConfig {
        // Generating a profile needs Android 9+; without root it needs Android 13+.
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":app"
}

baselineProfile {
    // Runs on a connected phone (Android 13+, or rooted). No emulator image is downloaded.
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}
