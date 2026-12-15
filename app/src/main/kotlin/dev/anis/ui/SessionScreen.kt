package dev.anis.ui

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
import dev.anis.AdhkarViewModel
import dev.anis.R
import dev.anis.data.Session

/** The list of a session's adhkar with today's counts. Tap one to count it, or Continue. */
@Composable
fun SessionScreen(
    viewModel: AdhkarViewModel,
    session: Session,
    onOpenDhikr: (index: Int) -> Unit,
) {
    val progress by viewModel.progress(session).collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()
    val started = progress.counts.values.any { it > 0 }

    ScreenScaffold(
        scrollState = listState,
        edgeButton = {
            EdgeButton(onClick = { onOpenDhikr(progress.firstOpenIndex) }) {
                Text(stringResource(if (started) R.string.continue_label else R.string.start))
            }
        },
    ) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(session.titleRes())) }
            }
            itemsIndexed(progress.adhkar, key = { _, dhikr -> dhikr.id }) { index, dhikr ->
                val done = progress.isDone(dhikr)
                Button(
                    onClick = { onOpenDhikr(index) },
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
            if (started) {
                item(key = "reset") {
                    ConfirmButton(
                        label = stringResource(R.string.start_over),
                        onConfirmed = { viewModel.resetSession(session) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
