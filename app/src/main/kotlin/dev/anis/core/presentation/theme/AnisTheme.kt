package dev.anis.core.presentation.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ButtonColors
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import java.util.Locale

/** The Islamic style: illumination colours, Amiri for the adhkar and Noto Kufi Arabic for the rest. */
@Composable
fun AnisTheme(content: @Composable () -> Unit) {
    val arabic = currentLocale().language == "ar"
    val typography = remember(arabic) { anisTypography(arabic) }
    MaterialTheme(
        colorScheme = AnisColorScheme,
        typography = typography,
        content = content,
    )
}

@Composable
@ReadOnlyComposable
internal fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/**
 * [value] in the digits of the interface language: Arabic-Indic (٣٣) in Arabic, Western (33) in
 * English, the same as the numbers formatted by the string resources.
 */
@Composable
@ReadOnlyComposable
fun localizedNumber(value: Int): String = String.format(currentLocale(), "%d", value)

/** Colours of a card: ink with ivory text, or bronze-gold when it is the chosen one. */
@Composable
fun anisCardColors(chosen: Boolean = false): ButtonColors = ButtonDefaults.filledTonalButtonColors(
    containerColor = if (chosen) AnisColors.GoldContainer else AnisColors.Ink,
    contentColor = if (chosen) AnisColors.OnGoldContainer else AnisColors.Ivory,
    secondaryContentColor = if (chosen) AnisColors.Gold else AnisColors.Parchment,
    iconColor = AnisColors.Gold,
)

/** The gold hairline around a card: [Brush] from [AnisColors], 1 dp wide. */
fun goldFrame(brush: Brush = AnisColors.GoldFrame): BorderStroke = BorderStroke(1.dp, brush)

/** Colours of the gold buttons at the bottom edge. */
@Composable
fun anisGoldButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = AnisColors.Gold,
    contentColor = AnisColors.OnGold,
)
