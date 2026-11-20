import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure

/** SDK and JDK levels shared by every module. */
internal object Versions {
    const val COMPILE_SDK = 37
    const val COMPILE_SDK_MINOR = 2
    const val TARGET_SDK = 37
    const val MIN_SDK = 26
    const val JAVA = 25
}

internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    commonExtension.apply {
        compileSdk = Versions.COMPILE_SDK
        compileSdkMinor = Versions.COMPILE_SDK_MINOR
        defaultConfig.minSdk = Versions.MIN_SDK
        compileOptions.sourceCompatibility = JavaVersion.toVersion(Versions.JAVA)
        compileOptions.targetCompatibility = JavaVersion.toVersion(Versions.JAVA)
    }

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(Versions.JAVA))
    }
}
