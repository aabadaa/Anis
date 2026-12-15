package dev.anis.feature.tasbih.presentation.buzz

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
import dev.anis.R
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.feature.tasbih.domain.TasbihPhrases
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.feature.tasbih.presentation.PickerEvent
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasbihBuzzRoot(
    onDone: () -> Unit,
    viewModel: TasbihBuzzViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            PickerEvent.Done -> onDone()
        }
    }
    TasbihBuzzScreen(state = state, onAction = viewModel::onAction)
}

/** How often the selected dhikr buzzes: every 7, 10, 33, 99, 100 or 1000, or never. */
@Composable
fun TasbihBuzzScreen(
    state: TasbihState,
    onAction: (TasbihBuzzAction) -> Unit,
) {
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
            items(TasbihPhrases.buzzChoices, key = { it }) { choice ->
                val selected = choice == state.target
                Button(
                    onClick = { onAction(TasbihBuzzAction.OnChoiceClick(choice)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (selected) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
                    label = { Text(if (choice > 0) choice.toString() else stringResource(R.string.off)) },
                )
            }
        }
    }
}
