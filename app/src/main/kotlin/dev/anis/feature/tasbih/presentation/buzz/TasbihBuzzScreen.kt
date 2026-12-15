package dev.anis.feature.tasbih.presentation.buzz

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
                OrnateHeader(
                    title = stringResource(R.string.buzz_title),
                    subtitle = state.phrase.text,
                    subtitleStyle = AnisType.Phrase,
                )
            }
            items(TasbihPhrases.buzzChoices, key = { it }) { choice ->
                val selected = choice == state.target
                AnisCard(
                    onClick = { onAction(TasbihBuzzAction.OnChoiceClick(choice)) },
                    chosen = selected,
                    frame = if (selected) AnisColors.GoldFrameStrong else AnisColors.GoldFrameSoft,
                    icon = if (selected) {
                        { SmallStar(Modifier.size(10.dp)) }
                    } else {
                        null
                    },
                    label = {
                        Text(
                            text = if (choice > 0) localizedNumber(choice) else stringResource(R.string.off),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
    }
}
