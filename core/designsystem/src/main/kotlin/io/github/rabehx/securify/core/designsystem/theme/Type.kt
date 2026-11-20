package io.github.rabehx.securify.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.rabehx.securify.core.designsystem.R

// The app uses two variable fonts:
//  - Google Sans Flex for Latin text (weight, width, roundness, grade and optical size axes).
//  - Noto Sans Arabic for Arabic text (weight and width axes).
// Each Material type role has a regular and an emphasized variant; the emphasized one is
// bolder, wider and rounder.

/** Variable font axis values for one variant of a type role. */
private data class Axes(
    val weight: Int,
    val width: Float = 100f,
    val roundness: Float = 0f,
)

/** Everything needed to build the regular and emphasized styles of one type role. */
private data class TypeRole(
    val size: TextUnit,
    val lineHeight: TextUnit,
    val tracking: TextUnit,
    val regular: Axes,
    val emphasized: Axes,
    /** Center glyphs vertically in the line box, used by labels inside buttons and chips. */
    val centered: Boolean = false,
    /** Use equal-width digits so numbers line up. */
    val tabularNumbers: Boolean = false,
)

private val DisplayLarge = TypeRole(
    size = 57.sp, lineHeight = 64.sp, tracking = (-0.25).sp,
    regular = Axes(400), emphasized = Axes(750, width = 125f, roundness = 50f),
)
private val DisplayMedium = TypeRole(
    size = 45.sp, lineHeight = 52.sp, tracking = 0.sp,
    regular = Axes(400), emphasized = Axes(700, width = 120f, roundness = 40f),
)
private val DisplaySmall = TypeRole(
    size = 36.sp, lineHeight = 44.sp, tracking = 0.sp,
    regular = Axes(400), emphasized = Axes(700, width = 115f, roundness = 35f),
)

private val HeadlineLarge = TypeRole(
    size = 32.sp, lineHeight = 38.sp, tracking = (-0.5).sp,
    regular = Axes(600, width = 110f, roundness = 25f), emphasized = Axes(750, width = 125f, roundness = 45f),
)
private val HeadlineMedium = TypeRole(
    size = 28.sp, lineHeight = 36.sp, tracking = 0.sp,
    regular = Axes(500, width = 105f, roundness = 20f), emphasized = Axes(700, width = 120f, roundness = 35f),
)
private val HeadlineSmall = TypeRole(
    size = 24.sp, lineHeight = 32.sp, tracking = 0.sp,
    regular = Axes(500, roundness = 15f), emphasized = Axes(700, width = 115f, roundness = 30f),
)

private val TitleLarge = TypeRole(
    size = 24.sp, lineHeight = 30.sp, tracking = 0.sp,
    regular = Axes(600, width = 110f, roundness = 25f), emphasized = Axes(700, width = 122f, roundness = 45f),
)
private val TitleMedium = TypeRole(
    size = 16.sp, lineHeight = 24.sp, tracking = 0.15.sp,
    regular = Axes(500, roundness = 10f), emphasized = Axes(650, width = 110f, roundness = 25f),
)
private val TitleSmall = TypeRole(
    size = 14.sp, lineHeight = 20.sp, tracking = 0.1.sp,
    regular = Axes(500, roundness = 10f), emphasized = Axes(700, width = 110f, roundness = 25f),
)

private val BodyLarge = TypeRole(
    size = 16.sp, lineHeight = 24.sp, tracking = 0.25.sp,
    regular = Axes(400), emphasized = Axes(650, width = 105f, roundness = 25f),
    tabularNumbers = true,
)
private val BodyMedium = TypeRole(
    size = 14.sp, lineHeight = 20.sp, tracking = 0.15.sp,
    regular = Axes(400), emphasized = Axes(500, width = 105f, roundness = 10f),
    tabularNumbers = true,
)
private val BodySmall = TypeRole(
    size = 12.sp, lineHeight = 16.sp, tracking = 0.1.sp,
    regular = Axes(400), emphasized = Axes(500),
)

private val LabelLarge = TypeRole(
    size = 16.sp, lineHeight = 22.sp, tracking = 0.1.sp,
    regular = Axes(600, width = 105f, roundness = 20f), emphasized = Axes(750, width = 118f, roundness = 40f),
    centered = true,
)
private val LabelMedium = TypeRole(
    size = 12.sp, lineHeight = 16.sp, tracking = 0.4.sp,
    regular = Axes(500, roundness = 10f), emphasized = Axes(650, width = 110f, roundness = 20f),
    centered = true,
)
private val LabelSmall = TypeRole(
    size = 12.sp, lineHeight = 16.sp, tracking = 0.1.sp,
    regular = Axes(350), emphasized = Axes(500, roundness = 10f),
    centered = true,
)

/** Emphasized text gets a slightly heavier grade so it stands out without reflowing. */
private const val EMPHASIZED_GRADE = 50

/** Arabic glyphs have taller ascenders and descenders, so lines need more room. */
private const val ARABIC_LINE_HEIGHT_SCALE = 1.18f

/** Noto Sans Arabic only supports widths up to 100. */
private const val ARABIC_MAX_WIDTH = 100f

private val CenteredLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private val LatinTypography by lazy { buildTypography(arabic = false) }
private val ArabicTypography by lazy { buildTypography(arabic = true) }

/** Returns cached app typography. When [arabic] is true, Arabic metrics and fonts take priority. */
internal fun appTypography(arabic: Boolean): Typography =
    if (arabic) ArabicTypography else LatinTypography

private fun buildTypography(arabic: Boolean): Typography {
    fun TypeRole.regular() = textStyle(this, regular, grade = 0, arabic = arabic)
    fun TypeRole.emphasized() = textStyle(this, emphasized, grade = EMPHASIZED_GRADE, arabic = arabic)

    return Typography(
        displayLarge = DisplayLarge.regular(),
        displayLargeEmphasized = DisplayLarge.emphasized(),
        displayMedium = DisplayMedium.regular(),
        displayMediumEmphasized = DisplayMedium.emphasized(),
        displaySmall = DisplaySmall.regular(),
        displaySmallEmphasized = DisplaySmall.emphasized(),
        headlineLarge = HeadlineLarge.regular(),
        headlineLargeEmphasized = HeadlineLarge.emphasized(),
        headlineMedium = HeadlineMedium.regular(),
        headlineMediumEmphasized = HeadlineMedium.emphasized(),
        headlineSmall = HeadlineSmall.regular(),
        headlineSmallEmphasized = HeadlineSmall.emphasized(),
        titleLarge = TitleLarge.regular(),
        titleLargeEmphasized = TitleLarge.emphasized(),
        titleMedium = TitleMedium.regular(),
        titleMediumEmphasized = TitleMedium.emphasized(),
        titleSmall = TitleSmall.regular(),
        titleSmallEmphasized = TitleSmall.emphasized(),
        bodyLarge = BodyLarge.regular(),
        bodyLargeEmphasized = BodyLarge.emphasized(),
        bodyMedium = BodyMedium.regular(),
        bodyMediumEmphasized = BodyMedium.emphasized(),
        bodySmall = BodySmall.regular(),
        bodySmallEmphasized = BodySmall.emphasized(),
        labelLarge = LabelLarge.regular(),
        labelLargeEmphasized = LabelLarge.emphasized(),
        labelMedium = LabelMedium.regular(),
        labelMediumEmphasized = LabelMedium.emphasized(),
        labelSmall = LabelSmall.regular(),
        labelSmallEmphasized = LabelSmall.emphasized(),
    )
}

private fun textStyle(role: TypeRole, axes: Axes, grade: Int, arabic: Boolean) = TextStyle(
    fontFamily = fontFamily(axes, grade, role.size, arabic),
    fontWeight = FontWeight(axes.weight),
    fontSize = role.size,
    lineHeight = if (arabic) role.lineHeight * ARABIC_LINE_HEIGHT_SCALE else role.lineHeight,
    letterSpacing = if (arabic) 0.sp else role.tracking,
    lineHeightStyle = if (arabic || role.centered) CenteredLineHeight else null,
    fontFeatureSettings = if (role.tabularNumbers) "tnum" else null,
)

/** The primary script's font comes first; the other one is the fallback for mixed text. */
private fun fontFamily(axes: Axes, grade: Int, size: TextUnit, arabic: Boolean): FontFamily {
    val latinFont = Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight(axes.weight),
        variationSettings = FontVariation.Settings(
            FontVariation.weight(axes.weight),
            FontVariation.width(axes.width),
            FontVariation.Setting("ROND", axes.roundness),
            FontVariation.grade(grade),
            FontVariation.opticalSizing(size),
        ),
    )
    val arabicFont = Font(
        resId = R.font.noto_sans_arabic,
        weight = FontWeight(axes.weight),
        variationSettings = FontVariation.Settings(
            FontVariation.weight(axes.weight),
            FontVariation.width(axes.width.coerceAtMost(ARABIC_MAX_WIDTH)),
        ),
    )
    return if (arabic) FontFamily(arabicFont, latinFont) else FontFamily(latinFont, arabicFont)
}

private fun codeFont(weight: FontWeight) = Font(
    resId = R.font.google_sans_code,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val CodeFontFamily = FontFamily(
    codeFont(FontWeight.Normal),
    codeFont(FontWeight.Medium),
    codeFont(FontWeight.Bold),
)

/** Monospace style for identifiers such as threat codes and package names. */
val Typography.codeMedium: TextStyle
    get() = bodyMedium.copy(
        fontFamily = CodeFontFamily,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum",
    )

/** Smaller monospace style for raw evidence such as file paths and hashes. */
val Typography.codeSmall: TextStyle
    get() = bodySmall.copy(
        fontFamily = CodeFontFamily,
        fontWeight = FontWeight.Normal,
        fontFeatureSettings = "tnum, zero",
    )
