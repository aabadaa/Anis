package dev.anis.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import dev.anis.AdhkarViewModel
import dev.anis.CountResult
import dev.anis.R
import dev.anis.data.Session
import dev.anis.input.CounterSurface
import dev.anis.input.rememberHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ADVANCE_DELAY_MS = 700L

/**
 * Counts one dhikr at a time. When its target is reached the screen moves to the next unfinished
 * dhikr (or, with auto-advance off, the next count moves on), and shows a closing screen at the end.
 */
@Composable
fun DhikrCounterScreen(
    viewModel: AdhkarViewModel,
    session: Session,
    startIndex: Int,
    onClose: () -> Unit,
) {
    val progress by viewModel.progress(session).collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()

    var index by rememberSaveable { mutableIntStateOf(startIndex) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var advanceJob by remember { mutableStateOf<Job?>(null) }

    KeepScreenOn()

    if (!progress.loaded) return
    val adhkar = progress.adhkar
    val current = index.coerceIn(0, adhkar.lastIndex)

    LaunchedEffect(finished) {
        if (finished) haptics.finished(settings.haptics)
    }

    if (finished) {
        FinishedContent(onClose = onClose)
        return
    }

    val dhikr = adhkar[current]
    val count = progress.countOf(dhikr)

    /** The next unfinished dhikr after the current one, wrapping round; null when all are done. */
    fun nextOpenIndex(): Int? {
        val order = (current + 1..adhkar.lastIndex) + (0 until current)
        // The current one was just finished, but the store may not have emitted it yet.
        return order.firstOrNull { !progress.isDone(adhkar[it]) }
    }

    fun moveOn() {
        val next = nextOpenIndex()
        if (next == null) finished = true else index = next
    }

    fun onCount() {
        if (advanceJob?.isActive == true) return
        val result = viewModel.count(session, dhikr)
        haptics.play(result, settings.haptics)
        when {
            result == CountResult.TARGET_REACHED && settings.autoAdvance ->
                advanceJob = scope.launch {
                    delay(ADVANCE_DELAY_MS)
                    moveOn()
                }
            result == CountResult.NO_CHANGE -> moveOn()
        }
    }

    ScreenScaffold { _ ->
        CounterSurface(
            onCount = ::onCount,
            onUndo = { viewModel.undo(session, dhikr) },
            gestureLabel = stringResource(R.string.count_action),
            modifier = Modifier.fillMaxSize(),
        ) { hint ->
            CircularProgressIndicator(
                progress = { count.toFloat() / dhikr.count },
                modifier = Modifier.fillMaxSize().padding(2.dp),
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.position_format, current + 1, adhkar.size),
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
                        text = stringResource(R.string.count_format, count, dhikr.count),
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
