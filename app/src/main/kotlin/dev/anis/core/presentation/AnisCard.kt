package dev.anis.core.presentation

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.SwitchButtonColors
import androidx.wear.compose.material3.SwitchButtonDefaults
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.anisCardColors
import dev.anis.core.presentation.theme.goldFrame

/**
 * A list card in the Islamic style: ink with a gold hairline [frame], or bronze-gold when
 * [chosen]. Takes the same slots as Wear's [Button].
 */
@Composable
fun AnisCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    chosen: Boolean = false,
    frame: Brush = AnisColors.GoldFrame,
    icon: (@Composable BoxScope.() -> Unit)? = null,
    secondaryLabel: (@Composable RowScope.() -> Unit)? = null,
    label: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        icon = icon,
        secondaryLabel = secondaryLabel,
        colors = anisCardColors(chosen),
        border = goldFrame(frame),
        label = label,
    )
}

/** Switches on ink cards: a gold track when on, a bronze outline when off. */
@Composable
fun anisSwitchColors(): SwitchButtonColors = SwitchButtonDefaults.switchButtonColors(
    checkedContainerColor = AnisColors.Ink,
    checkedContentColor = AnisColors.Ivory,
    checkedSecondaryContentColor = AnisColors.Parchment,
    checkedIconColor = AnisColors.Gold,
    checkedThumbColor = AnisColors.OnGold,
    checkedThumbIconColor = AnisColors.Gold,
    checkedTrackColor = AnisColors.Gold,
    checkedTrackBorderColor = AnisColors.Gold,
    uncheckedContainerColor = AnisColors.InkLow,
    uncheckedContentColor = AnisColors.Ivory,
    uncheckedSecondaryContentColor = AnisColors.Parchment,
    uncheckedIconColor = AnisColors.Parchment,
    uncheckedThumbColor = AnisColors.Parchment,
    uncheckedTrackColor = AnisColors.InkHigh,
    uncheckedTrackBorderColor = AnisColors.Bronze,
)
