plugins {
    alias(libs.plugins.self.library)
    alias(libs.plugins.self.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.rabehx.securify.core.datastore"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(libs.androidx.datastore.core)
    implementation(libs.kotlinx.serialization.protobuf)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
