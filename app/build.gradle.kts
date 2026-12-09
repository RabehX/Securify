import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import com.google.gms.googleservices.GoogleServicesPlugin.GoogleServicesPluginConfig
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.util.Properties

plugins {
    alias(libs.plugins.self.application)
    alias(libs.plugins.self.compose)
    alias(libs.plugins.self.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.gms) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.screenshot)
    alias(libs.plugins.baselineprofile)
}

val hasPlaySources = layout.projectDirectory.dir("src/play").asFile.exists()
if (hasPlaySources) {
    apply(plugin = libs.plugins.gms.get().pluginId)
    apply(plugin = libs.plugins.firebase.crashlytics.get().pluginId)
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
        versionCode = 20100
        versionName = "2.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Omit Google's encrypted DEPENDENCY_INFO_BLOCK so GitHub Release builds stay reproducible.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources.excludes += "DebugProbesKt.bin"
    }

    // The foss and play flavors come from the self.application convention plugin.
    productFlavors {
        named("foss") {
            // Rei ships 64-bit native libraries; exclude incomplete 32-bit ABIs.
            ndk {
                abiFilters += listOf("arm64-v8a", "x86_64")
            }
            if (hasPlaySources) {
                configure<CrashlyticsExtension> { mappingFileUploadEnabled = false }
            }
        }
        named("play") {
            ndk {
                abiFilters += listOf("arm64-v8a", "x86_64")
            }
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
            vcsInfo.include = false
            proguardFiles("proguard-rules.pro")
            ndk.debugSymbolLevel = "SYMBOL_TABLE"
        }
        debug {
            // Google's test app ID, so debug builds never request real ads.
            manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-3940256099942544~3347511713"
        }
    }
}

if (hasPlaySources) {
    // Foss builds have no google-services.json, and should contain zero Crashlytics/GMS generated resources.
    configure<GoogleServicesPluginConfig> {
        missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
    }
    tasks.configureEach {
        if (name.contains("Foss", ignoreCase = true) &&
            (name.contains("Crashlytics", ignoreCase = true) || name.contains("GoogleServices", ignoreCase = true))
        ) {
            enabled = false
        }
    }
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
    // Installs the Baseline Profile on devices that don't get it from Google Play (e.g. GitHub Releases).
    implementation(libs.androidx.profileinstaller)
    implementation(libs.android.material)
    implementation(libs.tabler.icon)

    "playImplementation"(platform(libs.firebase.bom))
    "playImplementation"(libs.integrity)
    "playImplementation"(libs.kotlinx.coroutines.play.services)
    "playImplementation"(libs.bundles.ads)
    "playImplementation"(libs.bundles.firebase)

    testImplementation(libs.bundles.testing)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    "screenshotTestImplementation"(platform(libs.androidx.compose.bom))
    "screenshotTestImplementation"(libs.screenshot.validation.api)
    "screenshotTestImplementation"(libs.androidx.compose.ui.tooling)
}
