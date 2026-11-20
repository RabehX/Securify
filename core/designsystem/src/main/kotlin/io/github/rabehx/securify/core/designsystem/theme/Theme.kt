package io.github.rabehx.securify.core.designsystem.theme

import android.os.Build
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.LayoutDirection
import com.materialkolor.DynamicMaterialExpressiveTheme
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec

fun isDynamicColorSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun AppTheme(
    useDarkTheme: Boolean,
    useDynamicColor: Boolean = false,
    seedColor: Long = 0xFF1F6F78,
    useAmoledTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Arabic is the only right-to-left language the app ships.
    val typography = appTypography(LocalLayoutDirection.current == LayoutDirection.Rtl)

    val effectiveSeedColor = if (useDynamicColor && isDynamicColorSupported()) {
        colorResource(android.R.color.system_accent1_500)
    } else {
        Color(seedColor)
    }

    DynamicMaterialExpressiveTheme(
        seedColor = effectiveSeedColor,
        isDark = useDarkTheme,
        isAmoled = useAmoledTheme,
        style = PaletteStyle.Expressive,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        motionScheme = MotionScheme.expressive(),
        typography = typography,
        animate = false,
        content = { ProvideHazeThemeDefaults(content) },
    )
}
