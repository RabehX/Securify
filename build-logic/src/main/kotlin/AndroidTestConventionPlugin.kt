@file:Suppress("unused")

import com.android.build.api.dsl.TestExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/** Instrumented test module that runs against the app's APK, such as benchmarks. */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            apply(plugin = "com.android.test")

            extensions.configure<TestExtension> {
                configureKotlinAndroid(this)
                // Same flavors as the app, so every app flavor can be tested.
                configureFlavors()
                defaultConfig.targetSdk = Versions.TARGET_SDK
            }
        }
}
