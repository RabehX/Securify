plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.android.gradle)
    implementation(libs.compose.gradle)
    implementation(libs.kotlin.gradle)
    implementation(libs.ksp.gradle)
}

gradlePlugin {
    plugins {
        register("self.application") {
            id = "self.application"
            implementationClass = "ApplicationConventionPlugin"
        }

        register("self.library") {
            id = "self.library"
            implementationClass = "LibraryConventionPlugin"
        }

        register("self.compose") {
            id = "self.compose"
            implementationClass = "ComposeConventionPlugin"
        }

        register("self.compose.library") {
            id = "self.compose.library"
            implementationClass = "ComposeLibraryConventionPlugin"
        }

        register("self.android.test") {
            id = "self.android.test"
            implementationClass = "AndroidTestConventionPlugin"
        }

        register("self.jvm.library") {
            id = "self.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }

        register("self.hilt") {
            id = "self.hilt"
            implementationClass = "HiltConventionPlugin"
        }
    }
}
