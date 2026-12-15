package io.vahuaer.word.ui.theme

import android.graphics.Typeface
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Spine Still — silver-gelatin archive design system.
 *
 * Single source of truth for colour, type, spacing, shape and motion tokens.
 * Every screen and component reads from here; nothing hard-codes palette
 * values outside this file except the seven home-screen widget styles, which
 * are product features with their own visual identities.
 *
 * Font substitutions on Android:
 *  - Avenir Next Condensed -> "sans-serif-condensed"
 *  - Futura                -> geometric sans / "sans-serif"
 *  - Avenir Next           -> system grotesk "sans-serif"
 *  - SF Mono               -> "monospace"
 */

@Immutable
data class SpineColors(
    val canvas: Color,
    val well: Color,
    val silver: Color,
    val pewter: Color,
    val graphite: Color,
    val ink: Color,
    val onInk: Color,
    val stillHighlight: Color,
    val stillShadow: Color
)

val SpineStillLightColors = SpineColors(
    canvas = Color(0xFFEBEAE8),
    well = Color(0xFFE1E0DD),
    silver = Color(0xFFC3C4C3),
    pewter = Color(0xFF8E8F8E),
    graphite = Color(0xFF5A5A5A),
    ink = Color(0xFF1C1C1C),
    onInk = Color(0xFFEBEAE8),
    stillHighlight = Color(0xFFF5F5F5),
    stillShadow = Color(0xFF0A0A0A)
)

val SpineStillDarkColors = SpineColors(
    canvas = Color(0xFF161616),
    well = Color(0xFF222222),
    silver = Color(0xFF3A3A3A),
    pewter = Color(0xFF6E6F6E),
    graphite = Color(0xFFA4A5A4),
    ink = Color(0xFFECEBE9),
    onInk = Color(0xFF161616),
    stillHighlight = Color(0xFFE8E8E8),
    stillShadow = Color(0xFF050505)
)

private val CondensedBold: FontFamily =
    FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))
private val CondensedSemiBold: FontFamily =
    FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))
private val CondensedRegular: FontFamily =
    FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
private val FuturaBold: FontFamily =
    FontFamily(Typeface.create("sans-serif", Typeface.BOLD))
private val FuturaMedium: FontFamily =
    FontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL))
private val Grotesk: FontFamily = FontFamily.SansSerif
private val Mono: FontFamily = FontFamily.Monospace

@Immutable
data class SpineTypography(
    val display: TextStyle,
    val screenTitle: TextStyle,
    val figure: TextStyle,
    val rowTitle: TextStyle,
    val label: TextStyle,
    val labelSmall: TextStyle,
    val spine: TextStyle,
    val badge: TextStyle,
    val badgeSmall: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val meta: TextStyle,
    val data: TextStyle,
    val dataLarge: TextStyle,
    val tab: TextStyle,
    val choice: TextStyle,
    val choiceQuiet: TextStyle,
    val button: TextStyle,
    val quoteHero: TextStyle,
    val quoteBody: TextStyle
)

val SpineStillTypography = SpineTypography(
    display = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    screenTitle = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    figure = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 46.sp,
        lineHeight = 46.sp,
        letterSpacing = 0.sp
    ),
    rowTitle = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    ),
    label = TextStyle(
        fontFamily = CondensedSemiBold,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 14.5.sp,
        letterSpacing = 2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = CondensedSemiBold,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.4.sp
    ),
    spine = TextStyle(
        fontFamily = FuturaBold,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 11.sp,
        letterSpacing = 4.2.sp
    ),
    badge = TextStyle(
        fontFamily = FuturaMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.8.sp
    ),
    badgeSmall = TextStyle(
        fontFamily = FuturaMedium,
        fontWeight = FontWeight.Medium,
        fontSize = 8.sp,
        lineHeight = 9.5.sp,
        letterSpacing = 1.4.sp
    ),
    body = TextStyle(
        fontFamily = Grotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = Grotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.5.sp,
        letterSpacing = 0.sp
    ),
    meta = TextStyle(
        fontFamily = Grotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 16.5.sp,
        letterSpacing = 0.sp
    ),
    data = TextStyle(
        fontFamily = Mono,
        fontWeight = FontWeight.Normal,
        fontSize = 10.5.sp,
        lineHeight = 12.5.sp,
        letterSpacing = 0.4.sp
    ),
    dataLarge = TextStyle(
        fontFamily = Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp
    ),
    tab = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 10.5.sp,
        letterSpacing = 1.4.sp
    ),
    choice = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp
    ),
    choiceQuiet = TextStyle(
        fontFamily = CondensedRegular,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp
    ),
    button = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 15.sp,
        letterSpacing = 1.6.sp
    ),
    quoteHero = TextStyle(
        fontFamily = CondensedBold,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp
    ),
    quoteBody = TextStyle(
        fontFamily = Grotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.sp
    )
)

object SpineStillDimens {
    val spineWidth: Dp = 40.dp
    val margin: Dp = 18.dp
    val rule: Dp = 0.75.dp
    val hairline: Dp = 0.5.dp
    val boxStroke: Dp = 1.dp
    val sectionGap: Dp = 26.dp
    val rowHeight: Dp = 42.dp
    val rowHeightTall: Dp = 84.dp
    val tabHeight: Dp = 56.dp
    val buttonHeight: Dp = 48.dp
    val choiceHeight: Dp = 42.dp
    val iconBox: Dp = 36.dp
    val boxInnerPadding: Dp = 12.dp
    val heroStillHeight: Dp = 222.dp
    val badgeWidth: Dp = 124.dp
    val badgeHeight: Dp = 86.dp
    val heroBadgeInset: Dp = 16.dp
    val heroBadgeOverhang: Dp = 43.dp
    val spineTopRhombus: Dp = 14.dp
    val spineRhombusSize: Dp = 10.dp
    val spineLabelBottom: Dp = 30.dp
    val radiusNone: Dp = 0.dp
    val dot: Dp = 999.dp
}

object SpineStillMotion {
    const val tabFadeIn: Int = 200
    const val tabFadeOut: Int = 140
    const val tabSlideIn: Int = 260
    const val tabSlideOut: Int = 180
    const val quoteIn: Int = 260
    const val quoteOut: Int = 150
    const val press: Int = 120
}
