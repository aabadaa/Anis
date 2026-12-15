package dev.anis.feature.adhkar.presentation.session

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.ConfirmButton
import dev.anis.feature.adhkar.presentation.titleRes
import org.koin.androidx.compose.koinViewModel

@Composable
fun SessionRoot(
    onOpenDhikr: (index: Int) -> Unit,
    viewModel: SessionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SessionScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is SessionAction.OnDhikrClick -> onOpenDhikr(action.index)
                SessionAction.OnContinueClick -> onOpenDhikr(state.progress.firstOpenIndex)
                else -> viewModel.onAction(action)
            }
        },
    )
}

/** The list of a session's adhkar with today's counts. Tap one to count it, or Continue. */
@Composable
fun SessionScreen(
    state: SessionState,
    onAction: (SessionAction) -> Unit,
) {
    val progress = state.progress
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = listState,
        edgeButton = {
            EdgeButton(onClick = { onAction(SessionAction.OnContinueClick) }) {
                Text(stringResource(if (progress.started) R.string.continue_label else R.string.start))
            }
        },
    ) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(progress.session.titleRes())) }
            }
            itemsIndexed(progress.adhkar, key = { _, dhikr -> dhikr.id }) { index, dhikr ->
                val done = progress.isDone(dhikr)
                Button(
                    onClick = { onAction(SessionAction.OnDhikrClick(index)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (done) ButtonDefaults.filledTonalButtonColors() else ButtonDefaults.buttonColors(),
                    secondaryLabel = {
                        Text(stringResource(R.string.count_format, progress.countOf(dhikr), dhikr.count))
                    },
                    label = {
                        Text(dhikr.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    },
                )
            }
            if (progress.started) {
                item(key = "reset") {
                    ConfirmButton(
                        label = stringResource(R.string.start_over),
                        onConfirmed = { onAction(SessionAction.OnStartOverConfirmed) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
