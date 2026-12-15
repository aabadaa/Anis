package dev.anis.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Text
import dev.anis.R
import kotlinx.coroutines.delay

/**
 * A button that needs two taps within three seconds, for resets that lose today's counts.
 * [compact] draws a small chip for tight spots, such as beside another chip on the tasbih.
 */
@Composable
fun ConfirmButton(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(armed) {
        if (armed) {
            delay(3_000)
            armed = false
        }
    }
    val onClick = {
        if (armed) {
            armed = false
            onConfirmed()
        } else {
            armed = true
        }
    }
    if (compact) {
        CompactButton(
            onClick = onClick,
            modifier = modifier,
            colors = ButtonDefaults.filledTonalButtonColors(),
            label = { Text(if (armed) stringResource(R.string.reset_confirm_short) else label) },
        )
    } else {
        FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            label = { Text(if (armed) stringResource(R.string.reset_confirm) else label) },
        )
    }
}
