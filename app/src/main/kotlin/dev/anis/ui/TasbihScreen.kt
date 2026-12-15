package dev.anis.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.AdhkarViewModel
import dev.anis.R
import dev.anis.input.CounterSurface
import dev.anis.input.rememberHaptics

/**
 * A free tasbih counter for the dhikr the person picked. The ring fills once per round
 * (33 or 100 by default, or what they chose) and vibrates at the end of each round.
 */
@Composable
fun TasbihScreen(
    viewModel: AdhkarViewModel,
    onPickPhrase: () -> Unit,
    onPickBuzz: () -> Unit,
) {
    val state by viewModel.tasbih.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    KeepScreenOn()

    ScreenScaffold { _ ->
        CounterSurface(
            onCount = { haptics.play(viewModel.countTasbih(), settings.haptics) },
            onUndo = viewModel::undoTasbih,
            gestureLabel = stringResource(R.string.count_action),
            modifier = Modifier.fillMaxSize(),
        ) { hint ->
            if (state.target > 0) {
                CircularProgressIndicator(
                    progress = {
                        // Full at the end of a round, then it starts again from empty.
                        if (state.count > 0 && state.count % state.target == 0) 1f
                        else (state.count % state.target).toFloat() / state.target
                    },
                    modifier = Modifier.fillMaxSize().padding(2.dp),
                )
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                CompactButton(
                    onClick = onPickPhrase,
                    label = {
                        Text(
                            text = state.phrase.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                hint {
                    Text(
                        text = state.count.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = if (state.target > 0) {
                        pluralStringResource(R.plurals.rounds_done, state.count / state.target, state.count / state.target, state.target)
                    } else {
                        stringResource(R.string.total_format, state.total)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactButton(
                        onClick = onPickBuzz,
                        label = { Text(buzzLabel(state.target)) },
                    )
                    ConfirmButton(
                        label = stringResource(R.string.reset),
                        onConfirmed = viewModel::resetTasbih,
                        compact = true,
                    )
                }
            }
        }
    }
}

/** "Every 33", or "Buzz off" when the round buzz is off. */
@Composable
internal fun buzzLabel(target: Int): String =
    if (target > 0) stringResource(R.string.buzz_every_format, target) else stringResource(R.string.buzz_off)
