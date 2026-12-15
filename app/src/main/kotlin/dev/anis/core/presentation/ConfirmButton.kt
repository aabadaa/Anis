package dev.anis.core.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.goldFrame
import kotlinx.coroutines.delay

/**
 * A reset that needs two taps within three seconds, because it loses today's counts.
 * The first tap arms it; [click] with it armed confirms.
 */
@Stable
class ConfirmState {
    var armed by mutableStateOf(false)
        internal set

    fun click(onConfirmed: () -> Unit) {
        if (armed) {
            armed = false
            onConfirmed()
        } else {
            armed = true
        }
    }
}

/** A [ConfirmState] that disarms itself three seconds after the first tap. */
@Composable
fun rememberConfirmState(): ConfirmState {
    val state = remember { ConfirmState() }
    LaunchedEffect(state.armed) {
        if (state.armed) {
            delay(3_000)
            state.armed = false
        }
    }
    return state
}

/** A full-width reset card. It turns coral when armed and asks for the second tap. */
@Composable
fun ConfirmButton(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val confirm = rememberConfirmState()
    val armed = confirm.armed
    Button(
        onClick = { confirm.click(onConfirmed) },
        modifier = modifier,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (armed) AnisColors.CoralDeep else AnisColors.Ink,
            contentColor = if (armed) AnisColors.CoralLight else AnisColors.Ivory,
        ),
        border = if (armed) goldFrame(SolidColor(AnisColors.Coral)) else goldFrame(AnisColors.GoldFrameSoft),
        label = {
            Text(
                text = if (armed) stringResource(R.string.reset_confirm) else label,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}
