import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Project
import java.util.Properties

internal fun ApplicationExtension.configureApplication(project: Project) {
    val settings = BuildSettings(project)

    defaultConfig {
        targetSdk = Versions.TARGET_SDK
        buildConfigField("String", "API_URL", "\"${settings["api.url", "API_URL"].orEmpty()}\"")
        val cloudProjectNumber = settings["cloud.projectNumber", "CLOUD_PROJECT_NUMBER"]?.toLongOrNull() ?: 0L
        buildConfigField("long", "CLOUD_PROJECT_NUMBER", "${cloudProjectNumber}L")
    }

    buildFeatures.buildConfig = true

    configureReleaseSigning(project, settings)
}

/**
 * Signs release builds when a keystore is configured, through environment variables (CI),
 * Gradle properties, local.properties or keystore.properties. Without one, release builds are
 * left unsigned.
 */
private fun ApplicationExtension.configureReleaseSigning(project: Project, settings: BuildSettings) {
    val keystore = project.loadProperties("keystore.properties")

    // Older keystore.properties files use "play"-prefixed keys.
    fun setting(key: String, envVar: String, legacyKey: String): String? =
        (settings[key, envVar] ?: keystore.getProperty(key) ?: keystore.getProperty(legacyKey))
            ?.takeIf { it.isNotBlank() }

    val storePath = setting("storeFile", "KEYSTORE_FILE", "playStoreFile") ?: return
    val storePassword = setting("storePassword", "KEYSTORE_PASSWORD", "playStorePassword") ?: return
    val keyAlias = setting("keyAlias", "KEY_ALIAS", "playKeyAlias") ?: return
    val keyPassword = setting("keyPassword", "KEY_PASSWORD", "playKeyPassword") ?: return
    val storeFile = project.rootProject.file(storePath).takeIf { it.exists() } ?: return

    val release = signingConfigs.create("release") {
        this.storeFile = storeFile
        this.storePassword = storePassword
        this.keyAlias = keyAlias
        this.keyPassword = keyPassword
        enableV3Signing = true
        enableV4Signing = true
    }
    buildTypes.named("release") { signingConfig = release }
}

/** Looks a setting up in environment variables (CI), then Gradle properties, then local.properties. */
private class BuildSettings(private val project: Project) {
    private val localProperties = project.loadProperties("local.properties")

    operator fun get(key: String, envVar: String): String? =
        project.providers.environmentVariable(envVar).orNull
            ?: project.providers.gradleProperty(key).orNull
            ?: localProperties.getProperty(key)
}

/** Reads a properties file in the root project through Gradle, so the configuration cache sees changes. */
private fun Project.loadProperties(fileName: String) = Properties().apply {
    val file = rootProject.layout.projectDirectory.file(fileName)
    providers.fileContents(file).asText.orNull?.let { load(it.reader()) }
}
