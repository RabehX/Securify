import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import com.google.gms.googleservices.GoogleServicesPlugin.GoogleServicesPluginConfig
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.util.Properties

plugins {
    alias(libs.plugins.self.application)
    alias(libs.plugins.self.compose)
    alias(libs.plugins.self.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.gms)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.screenshot)
    alias(libs.plugins.baselineprofile)
}

private fun Project.adMobSetting(key: String, envVar: String, fallback: String): String {
    fun load(fileName: String): String? =
        providers.fileContents(rootProject.layout.projectDirectory.file(fileName)).asText.orNull?.let { text ->
            Properties().apply { load(text.reader()) }.getProperty(key)
        }
    return (providers.environmentVariable(envVar).orNull
        ?: providers.gradleProperty(key).orNull
        ?: load("admob.properties")
        ?: load("local.properties"))
        ?.takeIf { it.isNotBlank() }
        ?: fallback
}

android {
    namespace = "io.github.rabehx.securify"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
    // Used to extract symbol tables from Rei's native libraries for release crash reports.
    ndkVersion = "30.0.14904198"

    defaultConfig {
        applicationId = "io.github.rabehx.securify"
        versionCode = 20000
        versionName = "2.0.0"
    }

    // The foss and play flavors themselves come from the self.application convention plugin.
    productFlavors {
        named("foss") {
            configure<CrashlyticsExtension> { mappingFileUploadEnabled = false }
        }
        named("play") {
            val adMobAppId = adMobSetting(
                key = "admob.appId",
                envVar = "ADMOB_APP_ID",
                fallback = "ca-app-pub-3940256099942544~3347511713",
            )
            val appOpenUnitId = adMobSetting(
                key = "admob.appOpenUnitId",
                envVar = "ADMOB_APP_OPEN_UNIT_ID",
                fallback = "ca-app-pub-3940256099942544/9257395921",
            )
            val nativeUnitId = adMobSetting(
                key = "admob.nativeUnitId",
                envVar = "ADMOB_NATIVE_UNIT_ID",
                fallback = "ca-app-pub-3940256099942544/2247696110",
            )
            buildConfigField("String", "APP_OPEN_AD_UNIT_ID", "\"$appOpenUnitId\"")
            buildConfigField("String", "NATIVE_AD_UNIT_ID", "\"$nativeUnitId\"")
            manifestPlaceholders["ADMOB_APP_ID"] = adMobAppId
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
            proguardFiles("proguard-rules.pro")
            ndk.debugSymbolLevel = "SYMBOL_TABLE"
        }
        debug {
            // Google's test app ID, so debug builds never request real ads.
            manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-3940256099942544~3347511713"
        }
    }
}

// Foss builds have no google-services.json, and that is fine.
configure<GoogleServicesPluginConfig> {
    missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}

baselineProfile {
    // One profile for both flavors: their startup code is almost the same.
    mergeIntoMain = true
    // Put startup classes first in the dex file, so less of it is read at launch.
    dexLayoutOptimization = true
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    baselineProfile(projects.baselineprofile)

    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.bundles.androidx)
    implementation(libs.bundles.lifecycle)
    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3)
    // Installs the Baseline Profile on devices that don't get it from Google Play (e.g. F-Droid).
    implementation(libs.androidx.profileinstaller)
    implementation(libs.android.material)
    implementation(libs.tabler.icon)

    "playImplementation"(platform(libs.firebase.bom))
    "playImplementation"(libs.bundles.ads)
    "playImplementation"(libs.bundles.firebase)

    testImplementation(libs.bundles.testing)
    "screenshotTestImplementation"(platform(libs.androidx.compose.bom))
    "screenshotTestImplementation"(libs.screenshot.validation.api)
    "screenshotTestImplementation"(libs.androidx.compose.ui.tooling)
}
