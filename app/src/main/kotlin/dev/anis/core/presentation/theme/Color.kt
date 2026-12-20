package dev.anis.core.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme

/**
 * The colours of an illuminated Mushaf, bright enough to read in daylight: black for the OLED
 * screen, a warm white for the words, bright illumination gold for what matters, and emerald,
 * lapis and coral from Islamic tilework. Every text colour has at least 14:1 contrast on black.
 */
object AnisColors {
    val Black = Color(0xFF000000)
    val Ivory = Color(0xFFFFF9EE)
    val Parchment = Color(0xFFEDE4CC)

    val Gold = Color(0xFFFFD98A)
    val GoldLight = Color(0xFFFFF5D6)
    val GoldDeep = Color(0xFFEBC062)
    val GoldContainer = Color(0xFF5C4818)
    val OnGold = Color(0xFF2B2007)
    val OnGoldContainer = Color(0xFFFFF9EE)
    val Bronze = Color(0xFFB3A57F)
    val BronzeDeep = Color(0xFF6E6450)

    val Emerald = Color(0xFFA6F5D6)
    val EmeraldLight = Color(0xFFC4F0DE)
    val EmeraldDeep = Color(0xFF124A3D)

    val Lapis = Color(0xFFC8D6FF)
    val LapisLight = Color(0xFFDCE4FF)
    val LapisDeep = Color(0xFF22356E)

    val Coral = Color(0xFFFFC4B8)
    val CoralLight = Color(0xFFFFDAD3)
    val CoralDeep = Color(0xFF7A2417)

    /** The dimmed counting screen: soft bronze for the count, a warm grey for words, dark lines. */
    val DimGold = Bronze
    val DimText = Color(0xFF8F8770)
    val DimLine = Color(0xFF3A4A45)

    /** Card surfaces: near-black with a trace of emerald. */
    val InkLow = Color(0xFF12211D)
    val Ink = Color(0xFF1A2D28)
    val InkHigh = Color(0xFF2E4640)

    /** Gilding for numbers and titles: light at the top, deeper gold below. */
    val GoldLeaf: Brush = Brush.verticalGradient(listOf(GoldLight, Gold, GoldDeep))

    /** A hairline frame of gold that fades in the middle, for cards. */
    val GoldFrame: Brush = Brush.linearGradient(
        listOf(Gold.copy(alpha = 0.9f), Gold.copy(alpha = 0.35f), Gold.copy(alpha = 0.8f)),
    )

    /** A quieter frame, for secondary cards. */
    val GoldFrameSoft: Brush = Brush.linearGradient(
        listOf(Gold.copy(alpha = 0.6f), Gold.copy(alpha = 0.25f), Gold.copy(alpha = 0.5f)),
    )

    /** A bright frame, for the current or chosen card. */
    val GoldFrameStrong: Brush = Brush.linearGradient(listOf(GoldLight, Gold.copy(alpha = 0.8f), Gold))
}

val AnisColorScheme = ColorScheme(
    primary = AnisColors.Gold,
    primaryDim = Color(0xFFE8C474),
    primaryContainer = AnisColors.GoldContainer,
    onPrimary = AnisColors.OnGold,
    onPrimaryContainer = AnisColors.OnGoldContainer,
    secondary = AnisColors.Emerald,
    secondaryDim = Color(0xFF86DDB9),
    secondaryContainer = AnisColors.EmeraldDeep,
    onSecondary = Color(0xFF00291F),
    onSecondaryContainer = AnisColors.EmeraldLight,
    tertiary = AnisColors.Lapis,
    tertiaryDim = Color(0xFFA3B8F0),
    tertiaryContainer = AnisColors.LapisDeep,
    onTertiary = Color(0xFF0E1B3F),
    onTertiaryContainer = AnisColors.LapisLight,
    surfaceContainerLow = AnisColors.InkLow,
    surfaceContainer = AnisColors.Ink,
    surfaceContainerHigh = AnisColors.InkHigh,
    onSurface = AnisColors.Ivory,
    onSurfaceVariant = AnisColors.Parchment,
    outline = AnisColors.Bronze,
    outlineVariant = AnisColors.BronzeDeep,
    background = AnisColors.Black,
    onBackground = AnisColors.Ivory,
    error = AnisColors.Coral,
    errorDim = Color(0xFFF2A496),
    errorContainer = AnisColors.CoralDeep,
    onError = Color(0xFF4A0D05),
    onErrorContainer = AnisColors.CoralLight,
)

/**
 * The stone a misbaha is made of: amber for the morning, lapis for the evening, emerald for the
 * free tasbih. [fleck] is the glint on a bead; lapis has flecks of gold.
 */
@Immutable
data class BeadTint(
    val light: Color,
    val base: Color,
    val deep: Color,
    val fleck: Color,
)

object BeadTints {
    val Amber = BeadTint(
        light = Color(0xFFFFF1C9),
        base = AnisColors.Gold,
        deep = Color(0xFFB8913F),
        fleck = Color.White,
    )
    val Lapis = BeadTint(
        light = Color(0xFFC9D6FF),
        base = Color(0xFF6F8EE6),
        deep = Color(0xFF26408F),
        fleck = AnisColors.GoldLight,
    )
    val Emerald = BeadTint(
        light = AnisColors.EmeraldLight,
        base = Color(0xFF4FBF96),
        deep = Color(0xFF1B6B53),
        fleck = Color.White,
    )
}
