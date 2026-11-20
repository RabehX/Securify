import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

internal fun Project.configureCompose(
    commonExtension: CommonExtension,
) {
    apply(plugin = "org.jetbrains.kotlin.plugin.compose")

    commonExtension.apply {
        buildFeatures.apply {
            compose = true
        }
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            optIn.addAll(
                listOf(
                    "androidx.compose.material3.ExperimentalMaterial3Api",
                    "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
                ),
            )
        }
    }

    val bom = libs.findLibrary("androidx.compose.bom").get()
    dependencies {
        "implementation"(platform(bom))
        "implementation"(libs.findBundle("compose").get())
        "implementation"(libs.findLibrary("androidx.compose.material3").get())
        "debugImplementation"(libs.findLibrary("androidx.compose.ui.tooling").get())
    }
}
