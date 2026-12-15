package dev.anis.feature.tasbih.presentation.phrase

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.feature.tasbih.domain.TasbihPhrases
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.feature.tasbih.presentation.PickerEvent
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasbihPhraseRoot(
    onDone: () -> Unit,
    viewModel: TasbihPhraseViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            PickerEvent.Done -> onDone()
        }
    }
    TasbihPhraseScreen(state = state, onAction = viewModel::onAction)
}

/** The list of tasbih adhkar, each with its count. Picking one selects it and goes back. */
@Composable
fun TasbihPhraseScreen(
    state: TasbihState,
    onAction: (TasbihPhraseAction) -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(R.string.choose_dhikr)) }
            }
            items(TasbihPhrases.all, key = { it.id }) { phrase ->
                val selected = phrase.id == state.phraseId
                Button(
                    onClick = { onAction(TasbihPhraseAction.OnPhraseClick(phrase.id)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
                    label = { Text(phrase.text, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    secondaryLabel = { Text(state.countOf(phrase.id).toString()) },
                )
            }
        }
    }
}
