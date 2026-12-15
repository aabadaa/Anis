package dev.anis.core.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme

/**
 * The colours of an illuminated Mushaf at night: black for the OLED screen, ivory for the words,
 * illumination gold for what matters, and emerald, lapis and coral from Islamic tilework.
 * Every text colour has at least 10:1 contrast on black.
 */
object AnisColors {
    val Black = Color(0xFF000000)
    val Ivory = Color(0xFFF4ECD8)
    val Parchment = Color(0xFFBDB29A)

    val Gold = Color(0xFFE6C77E)
    val GoldLight = Color(0xFFF7E3A3)
    val GoldDeep = Color(0xFFB8913F)
    val GoldContainer = Color(0xFF4A3A16)
    val OnGold = Color(0xFF2B2007)
    val OnGoldContainer = Color(0xFFF8E6B8)
    val Bronze = Color(0xFF7A6E55)
    val BronzeDeep = Color(0xFF3D372B)

    val Emerald = Color(0xFF7FD3B3)
    val EmeraldLight = Color(0xFFC4F0DE)
    val EmeraldDeep = Color(0xFF124A3D)

    val Lapis = Color(0xFFA9BDF5)
    val LapisLight = Color(0xFFDCE4FF)
    val LapisDeep = Color(0xFF22356E)

    val Coral = Color(0xFFFFB3A6)
    val CoralLight = Color(0xFFFFDAD3)
    val CoralDeep = Color(0xFF6B1D13)

    /** Card surfaces: near-black with a trace of emerald. */
    val InkLow = Color(0xFF0C1613)
    val Ink = Color(0xFF12211D)
    val InkHigh = Color(0xFF1A2D28)

    /** Gilding for numbers and titles: light at the top, deeper gold below. */
    val GoldLeaf: Brush = Brush.verticalGradient(listOf(GoldLight, Gold, GoldDeep))

    /** A hairline frame of gold that fades in the middle, for cards. */
    val GoldFrame: Brush = Brush.linearGradient(
        listOf(Gold.copy(alpha = 0.55f), Gold.copy(alpha = 0.10f), Gold.copy(alpha = 0.45f)),
    )

    /** A quieter frame, for secondary cards. */
    val GoldFrameSoft: Brush = Brush.linearGradient(
        listOf(Gold.copy(alpha = 0.22f), Gold.copy(alpha = 0.04f), Gold.copy(alpha = 0.18f)),
    )

    /** A bright frame, for the current or chosen card. */
    val GoldFrameStrong: Brush = Brush.linearGradient(listOf(GoldLight, Gold.copy(alpha = 0.5f), Gold))
}

val AnisColorScheme = ColorScheme(
    primary = AnisColors.Gold,
    primaryDim = Color(0xFFC7A65E),
    primaryContainer = AnisColors.GoldContainer,
    onPrimary = AnisColors.OnGold,
    onPrimaryContainer = AnisColors.OnGoldContainer,
    secondary = AnisColors.Emerald,
    secondaryDim = Color(0xFF5DB394),
    secondaryContainer = AnisColors.EmeraldDeep,
    onSecondary = Color(0xFF00291F),
    onSecondaryContainer = AnisColors.EmeraldLight,
    tertiary = AnisColors.Lapis,
    tertiaryDim = Color(0xFF8399D9),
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
    errorDim = Color(0xFFE8907F),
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
        deep = AnisColors.GoldDeep,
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
