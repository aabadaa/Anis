package dev.anis.ui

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
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.AdhkarViewModel
import dev.anis.R
import dev.anis.data.BUZZ_CHOICES
import dev.anis.data.TASBIH_PHRASES

/** The list of tasbih adhkar, each with its count. Picking one selects it and goes back. */
@Composable
fun TasbihPhraseScreen(viewModel: AdhkarViewModel, onDone: () -> Unit) {
    val state by viewModel.tasbih.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(R.string.choose_dhikr)) }
            }
            items(TASBIH_PHRASES, key = { it.id }) { phrase ->
                val selected = phrase.id == state.phraseId
                Button(
                    onClick = {
                        viewModel.selectTasbihPhrase(phrase.id)
                        onDone()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
                    label = { Text(phrase.text, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    secondaryLabel = { Text(state.countOf(phrase.id).toString()) },
                )
            }
        }
    }
}

/** How often the selected dhikr buzzes: every 7, 10, 33, 99, 100 or 1000, or never. */
@Composable
fun TasbihBuzzScreen(viewModel: AdhkarViewModel, onDone: () -> Unit) {
    val state by viewModel.tasbih.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(R.string.buzz_title)) }
            }
            item {
                Text(
                    text = state.phrase.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(BUZZ_CHOICES, key = { it }) { choice ->
                val selected = choice == state.target
                Button(
                    onClick = {
                        viewModel.setTasbihTarget(choice)
                        onDone()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
                    label = { Text(if (choice > 0) choice.toString() else stringResource(R.string.off)) },
                )
            }
        }
    }
}
