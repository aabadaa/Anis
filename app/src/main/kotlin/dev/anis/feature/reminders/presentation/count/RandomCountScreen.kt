package dev.anis.feature.reminders.presentation.count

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
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.RotaryStepper
import dev.anis.core.presentation.StepButton
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.localizedNumber
import org.koin.androidx.compose.koinViewModel

@Composable
fun RandomCountRoot(viewModel: RandomCountViewModel = koinViewModel()) {
    val count by viewModel.state.collectAsStateWithLifecycle()
    RandomCountScreen(count = count, onAction = viewModel::onAction)
}

/** How many a day, with the bezel or crown (or − / +), like the pinch sensitivity screen. */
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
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
                Text(
                    text = pluralStringResource(R.plurals.reminder_per_day, count),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AnisColors.Ivory,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.reminder_turn_bezel),
                    style = MaterialTheme.typography.bodySmall,
                    color = AnisColors.Parchment,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
