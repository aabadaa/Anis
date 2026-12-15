package dev.anis.feature.adhkar.presentation.counter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.feature.adhkar.presentation.titleRes
import dev.anis.core.presentation.CounterSurface
import dev.anis.core.presentation.CountingSession
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.rememberHaptics
import org.koin.androidx.compose.koinViewModel

@Composable
fun DhikrCounterRoot(
    onClose: () -> Unit,
    viewModel: DhikrCounterViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DhikrCounterEvent.Counted -> haptics.play(event.result)
            DhikrCounterEvent.SessionFinished -> haptics.finished()
        }
    }

    DhikrCounterScreen(
        state = state,
        onAction = { action ->
            when (action) {
                DhikrCounterAction.OnCloseClick -> onClose()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@Composable
fun DhikrCounterScreen(
    state: DhikrCounterState,
    onAction: (DhikrCounterAction) -> Unit,
) {
    CountingSession(label = stringResource(state.progress.session.titleRes())) {
        DhikrCounterContent(state, onAction)
    }
}

@Composable
private fun DhikrCounterContent(
    state: DhikrCounterState,
    onAction: (DhikrCounterAction) -> Unit,
) {
    if (state.finished) {
        FinishedContent(onClose = { onAction(DhikrCounterAction.OnCloseClick) })
        return
    }
    val dhikr = state.dhikr ?: return
    // Read through State so the ring redraws on every count, not only when the lambda changes.
    val ringProgress by rememberUpdatedState(state.count.toFloat() / dhikr.count)

    ScreenScaffold { _ ->
        CounterSurface(
            onCount = { onAction(DhikrCounterAction.OnCount) },
            onUndo = { onAction(DhikrCounterAction.OnUndo) },
            gestureLabel = stringResource(R.string.count_action),
            modifier = Modifier.fillMaxSize(),
        ) { hint ->
            CircularProgressIndicator(
                progress = { ringProgress },
                modifier = Modifier.fillMaxSize().padding(2.dp),
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.position_format, state.index + 1, state.total),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                key(dhikr.id) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = dhikr.text,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                hint {
                    Text(
                        text = stringResource(R.string.count_format, state.count, dhikr.count),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun FinishedContent(onClose: () -> Unit) {
    ScreenScaffold { _ ->
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.done_message),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onClose,
                modifier = Modifier.padding(top = 12.dp),
                label = { Text(stringResource(R.string.back)) },
            )
        }
    }
}
