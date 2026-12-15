package dev.anis.feature.tasbih.presentation.phrase

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.ornament.SmallStar
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.localizedNumber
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
                OrnateHeader(stringResource(R.string.choose_dhikr))
            }
            items(TasbihPhrases.all, key = { it.id }) { phrase ->
                val selected = phrase.id == state.phraseId
                AnisCard(
                    onClick = { onAction(TasbihPhraseAction.OnPhraseClick(phrase.id)) },
                    chosen = selected,
                    frame = if (selected) AnisColors.GoldFrameStrong else AnisColors.GoldFrameSoft,
                    icon = if (selected) {
                        { SmallStar(Modifier.size(10.dp)) }
                    } else {
                        null
                    },
                    secondaryLabel = { Text(localizedNumber(state.countOf(phrase.id)), maxLines = 1) },
                    label = { Text(phrase.text, style = AnisType.Phrase, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
    }
}
