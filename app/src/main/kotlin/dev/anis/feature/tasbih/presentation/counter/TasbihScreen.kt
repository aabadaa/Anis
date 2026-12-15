package dev.anis.feature.tasbih.presentation.counter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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
import dev.anis.R
import dev.anis.core.presentation.ConfirmButton
import dev.anis.core.presentation.CounterSurface
import dev.anis.core.presentation.CountingSession
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.rememberHaptics
import dev.anis.feature.tasbih.domain.TasbihState
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasbihRoot(
    onPickPhrase: () -> Unit,
    onPickBuzz: () -> Unit,
    viewModel: TasbihViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is TasbihEvent.Counted -> haptics.play(event.result)
        }
    }

    TasbihScreen(
        state = state,
        onAction = { action ->
            when (action) {
                TasbihAction.OnPhraseClick -> onPickPhrase()
                TasbihAction.OnBuzzClick -> onPickBuzz()
                else -> viewModel.onAction(action)
            }
        },
    )
}

/**
 * A free tasbih counter for the dhikr the person picked. The ring fills once per round
 * (33 or 100 by default, or what they chose) and vibrates at the end of each round.
 */
@Composable
fun TasbihScreen(
    state: TasbihState,
    onAction: (TasbihAction) -> Unit,
) {
    CountingSession(label = stringResource(R.string.tasbih)) {
        TasbihContent(state, onAction)
    }
}

@Composable
private fun TasbihContent(
    state: TasbihState,
    onAction: (TasbihAction) -> Unit,
) {
    // Full at the end of a round, then it starts again from empty. Read through State so the
    // ring redraws on every count.
    val ringProgress by rememberUpdatedState(
        when {
            state.target <= 0 -> 0f
            state.count > 0 && state.count % state.target == 0 -> 1f
            else -> (state.count % state.target).toFloat() / state.target
        },
    )

    ScreenScaffold { _ ->
        CounterSurface(
            onCount = { onAction(TasbihAction.OnCount) },
            onUndo = { onAction(TasbihAction.OnUndo) },
            gestureLabel = stringResource(R.string.count_action),
            modifier = Modifier.fillMaxSize(),
        ) { hint ->
            if (state.target > 0) {
                CircularProgressIndicator(
                    progress = { ringProgress },
                    modifier = Modifier.fillMaxSize().padding(2.dp),
                )
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                CompactButton(
                    onClick = { onAction(TasbihAction.OnPhraseClick) },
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
                        onClick = { onAction(TasbihAction.OnBuzzClick) },
                        label = { Text(buzzLabel(state.target)) },
                    )
                    ConfirmButton(
                        label = stringResource(R.string.reset),
                        onConfirmed = { onAction(TasbihAction.OnResetConfirmed) },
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
