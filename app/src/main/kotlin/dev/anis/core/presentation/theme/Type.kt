package dev.anis.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Typography
import dev.anis.R

/** Amiri, a classical Naskh by Khaled Hosny, for the adhkar. SIL Open Font License 1.1. */
val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

@OptIn(ExperimentalTextApi::class)
private fun notoKufi(weight: Int) = Font(
    resId = R.font.noto_kufi_arabic,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/**
 * Noto Kufi Arabic, a compact Kufi drawn for screens, for titles, labels and numbers.
 * Variable weight; SIL Open Font License 1.1.
 */
val NotoKufiArabic = FontFamily(notoKufi(400), notoKufi(500), notoKufi(600), notoKufi(700))

/**
 * Wear's type scale in the Islamic style. Titles, numbers and display text use Noto Kufi Arabic,
 * and so do labels in Arabic; in English, labels keep the system font. Body text keeps the system
 * font. Sizes sit a step under Wear's defaults so titles stay calm on a small round screen, and
 * Arabic gets more line height and no letter spacing, so tashkeel never touches the line above.
 */
internal fun anisTypography(arabic: Boolean): Typography {
    val base = Typography()
    fun TextStyle.kufi(size: TextUnit, lineHeight: TextUnit) =
        copy(fontFamily = NotoKufiArabic, fontSize = size, lineHeight = lineHeight, letterSpacing = 0.sp)
    // Labels and notes a weight bolder than Wear's, so they stay clear in daylight.
    fun TextStyle.label(size: TextUnit, lineHeight: TextUnit) =
        (if (arabic) kufi(size, lineHeight) else copy(fontSize = size, lineHeight = lineHeight))
            .copy(fontWeight = FontWeight.SemiBold)
    fun TextStyle.body(lineHeight: TextUnit) =
        (if (arabic) copy(letterSpacing = 0.sp, lineHeight = lineHeight) else this).copy(fontWeight = FontWeight.Medium)

    return base.copy(
        displayLarge = base.displayLarge.kufi(40.sp, 50.sp),
        displayMedium = base.displayMedium.kufi(30.sp, 40.sp),
        displaySmall = base.displaySmall.kufi(24.sp, 32.sp),
        titleLarge = base.titleLarge.kufi(18.sp, 26.sp),
        titleMedium = base.titleMedium.kufi(14.sp, 21.sp),
        titleSmall = base.titleSmall.kufi(13.sp, 19.sp),
        labelLarge = base.labelLarge.label(15.sp, 22.sp),
        labelMedium = base.labelMedium.label(14.sp, 20.sp),
        labelSmall = base.labelSmall.label(12.sp, 17.sp),
        bodyLarge = base.bodyLarge.body(24.sp),
        bodyMedium = base.bodyMedium.body(21.sp),
        bodySmall = base.bodySmall.body(18.sp),
        bodyExtraSmall = base.bodyExtraSmall.body(15.sp),
        numeralExtraLarge = base.numeralExtraLarge.kufi(60.sp, 66.sp),
        numeralLarge = base.numeralLarge.kufi(50.sp, 56.sp),
        numeralMedium = base.numeralMedium.kufi(40.sp, 46.sp),
        numeralSmall = base.numeralSmall.kufi(30.sp, 36.sp),
        numeralExtraSmall = base.numeralExtraSmall.kufi(24.sp, 30.sp),
    )
}

/** Text styles outside Wear's type scale. */
object AnisType {
    private val centredLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

    /** Arabic religious text is always set right to left in Amiri, whatever the interface language. */
    private val arabicText = TextStyle(
        fontFamily = Amiri,
        textDirection = TextDirection.Rtl,
        localeList = LocaleList("ar"),
        lineHeightStyle = centredLines,
    )

    private val kufi = TextStyle(
        fontFamily = NotoKufiArabic,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
        lineHeightStyle = centredLines,
    )

    /** The app's name on the home screen. */
    val AppTitle = kufi.copy(fontSize = 19.sp, lineHeight = 26.sp)

    /** A dhikr on the counter, at a size that keeps its tashkeel clear. */
    val Dhikr = arabicText.copy(fontSize = 18.sp, lineHeight = 31.sp, textAlign = TextAlign.Center)

    /** A dhikr in the session list, two lines at most. */
    val DhikrInList = arabicText.copy(fontSize = 15.sp, lineHeight = 24.sp)

    /** A tasbih phrase on its chip and in the picker. */
    val Phrase = arabicText.copy(fontSize = 15.5.sp, lineHeight = 22.sp)

    /** تقبّل الله, at the end of a session. */
    val Blessing = arabicText.copy(
        fontSize = 28.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )

    /** The count on the adhkar counter. */
    val Count = kufi.copy(fontSize = 30.sp, lineHeight = 36.sp)

    /** The target after the count: "/ 3". */
    val CountTarget = kufi.copy(fontWeight = FontWeight.Medium, fontSize = 13.5.sp, lineHeight = 19.sp)

    /** The count on the free tasbih, the largest thing on its screen. */
    val CountLarge = kufi.copy(fontSize = 40.sp, lineHeight = 52.sp)
}

/** A count drawn as a thin bronze outline, for a dimmed counting screen. */
@Composable
fun TextStyle.outlined(): TextStyle {
    val width = with(LocalDensity.current) { 1.dp.toPx() }
    return copy(color = AnisColors.DimGold, drawStyle = Stroke(width = width))
}
