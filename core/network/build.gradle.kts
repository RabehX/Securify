plugins {
    alias(libs.plugins.self.library)
    alias(libs.plugins.self.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.rabehx.securify.core.network"
}

dependencies {
    implementation(libs.bundles.network)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
