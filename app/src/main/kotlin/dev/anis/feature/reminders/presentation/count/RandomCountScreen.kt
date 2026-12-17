package dev.anis.feature.reminders.presentation.count

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.RotaryStepper
import dev.anis.core.presentation.StepButton
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.anisGoldButtonColors
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.core.presentation.theme.localizedNumber
import org.koin.androidx.compose.koinViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RandomCountRoot(
    onDone: () -> Unit,
    viewModel: RandomCountViewModel = koinViewModel(),
) {
    val count by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            RandomCountEvent.Saved -> onDone()
        }
    }
    RandomCountScreen(count = count ?: return, onAction = viewModel::onAction)
}

/**
 * How many a day, with the bezel or crown (or − / +), like the pinch sensitivity screen, with the
 * allowed range under it and a Save button.
 */
@Composable
fun RandomCountScreen(count: Int, onAction: (RandomCountAction) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val rotary = remember { RotaryStepper() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    ScreenScaffold {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onRotaryScrollEvent { event ->
                    val step = rotary.step(event.verticalScrollPixels)
                    if (step != 0) onAction(RandomCountAction.OnStep(step))
                    true
                }
                .focusRequester(focusRequester)
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, end = 30.dp, top = 30.dp, bottom = 52.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.reminder_how_many),
                    style = MaterialTheme.typography.titleSmall,
                    color = AnisColors.Gold,
                    textAlign = TextAlign.Center,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    StepButton({ onAction(RandomCountAction.OnStep(-1)) }, stringResource(R.string.reminder_fewer), plus = false)
                    Text(text = localizedNumber(count), style = AnisType.CountLarge, color = AnisColors.Ivory)
                    StepButton({ onAction(RandomCountAction.OnStep(1)) }, stringResource(R.string.reminder_more), plus = true)
                }
            }
            BezelScale(count = count, modifier = Modifier.fillMaxSize())
            EdgeButton(
                onClick = { onAction(RandomCountAction.OnSave) },
                modifier = Modifier.align(Alignment.BottomCenter),
                buttonSize = EdgeButtonSize.ExtraSmall,
                colors = anisGoldButtonColors(),
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

/**
 * The range 1 to 10 as beads along the screen's edge, around the Save button, lit up to [count].
 * 1 sits at the right and 10 at the left, so turning the bezel clockwise walks the beads the same
 * way in either language.
 */
@Composable
private fun BezelScale(count: Int, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = AnisColors.Gold)
    val first = localizedNumber(ReminderSettings.MIN_PER_DAY)
    val last = localizedNumber(ReminderSettings.MAX_PER_DAY)
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2 - 9.dp.toPx()
        val beads = ReminderSettings.MAX_PER_DAY - ReminderSettings.MIN_PER_DAY + 1
        val half = beads / 2
        fun point(degrees: Float, r: Float = radius) = Offset(
            center.x + r * cos(Math.toRadians(degrees.toDouble())).toFloat(),
            center.y + r * sin(Math.toRadians(degrees.toDouble())).toFloat(),
        )
        // Two arcs of beads either side of the button: 10° to 58° and 122° to 170° (0° is 3 o'clock, clockwise).
        val angles = List(beads) { i ->
            if (i < half) 10f + i * 12f else 122f + (i - half) * 12f
        }
        angles.forEachIndexed { i, degrees ->
            val lit = i < count - ReminderSettings.MIN_PER_DAY + 1
            drawCircle(
                color = if (lit) AnisColors.Gold else AnisColors.BronzeDeep,
                radius = if (lit) 4.dp.toPx() else 3.dp.toPx(),
                center = point(degrees),
            )
        }
        listOf(first to angles.first() - 9f, last to angles.last() + 9f).forEach { (text, degrees) ->
            val layout = measurer.measure(text, labelStyle)
            val at = point(degrees, radius - 2.dp.toPx())
            drawText(layout, topLeft = Offset(at.x - layout.size.width / 2, at.y - layout.size.height / 2))
        }
    }
}
