@file:Suppress("unused")

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.ApplicationProductFlavor
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class ApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            apply(plugin = "com.android.application")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                configureApplication(target)
                configureFlavors { flavor ->
                    (this as ApplicationProductFlavor).apply {
                        isDefault = flavor.isDefault
                        versionNameSuffix = "-${flavor.flavorName}"
                        buildConfigField("boolean", "IS_PLAY_STORE", "${flavor == SecurifyFlavor.Play}")
                    }
                }
            }
        }
}
