import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.ProductFlavor

internal const val FLAVOR_DIMENSION = "distribution"

/** Where the app is distributed. Every module with flavors uses this one list, so they always match. */
enum class SecurifyFlavor(val isDefault: Boolean = false) {
    /** GitHub Releases and Obtainium: ad-free, telemetry-free build with no Google services. */
    Foss(isDefault = true),

    /** Google Play: adds AdMob, ad consent and Firebase. */
    Play,
    ;

    val flavorName: String = name.lowercase()
}

internal fun CommonExtension.configureFlavors(
    configure: ProductFlavor.(SecurifyFlavor) -> Unit = {},
) {
    flavorDimensions += FLAVOR_DIMENSION
    SecurifyFlavor.entries.forEach { flavor ->
        productFlavors.create(flavor.flavorName).apply {
            dimension = FLAVOR_DIMENSION
            configure(flavor)
        }
    }
}
