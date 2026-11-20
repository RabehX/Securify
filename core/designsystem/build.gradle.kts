plugins {
    alias(libs.plugins.self.library)
    alias(libs.plugins.self.compose.library)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "io.github.rabehx.securify.core.designsystem"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    implementation(libs.material.kolor)
    implementation(libs.bundles.haze)
    implementation(libs.tabler.icon)
    "screenshotTestImplementation"(platform(libs.androidx.compose.bom))
    "screenshotTestImplementation"(libs.screenshot.validation.api)
    "screenshotTestImplementation"(libs.androidx.compose.ui.tooling)
}
