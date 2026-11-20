plugins {
    alias(libs.plugins.self.library)
    alias(libs.plugins.self.hilt)
}

android {
    namespace = "io.github.rabehx.securify.core.data"
}

dependencies {
    // Only the app's own models appear in the repository APIs; network and Rei types stay inside.
    api(projects.core.model)

    implementation(projects.core.common)
    implementation(projects.core.datastore)
    implementation(projects.core.network)
    implementation(libs.rei)
    implementation(libs.androidx.appcompat)
    implementation(libs.integrity)
    implementation(libs.kotlinx.coroutines.play.services)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
