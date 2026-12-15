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
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ConfirmButton
import dev.anis.core.presentation.ornament.BadgeState
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.ornament.StarBadge
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.anisGoldButtonColors
import dev.anis.core.presentation.theme.localizedNumber
import dev.anis.feature.adhkar.presentation.emblem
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

/**
 * The list of a session's adhkar with today's counts. Each has its number in a khatam: gold with
 * a tick when done, outlined in gold for the one to count next. Tap one to count it, or Continue.
 */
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
            EdgeButton(
                onClick = { onAction(SessionAction.OnContinueClick) },
                colors = anisGoldButtonColors(),
            ) {
                Text(stringResource(if (progress.started) R.string.continue_label else R.string.start))
            }
        },
    ) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                OrnateHeader(
                    title = stringResource(progress.session.titleRes()),
                    emblem = progress.session.emblem,
                    subtitle = if (progress.loaded) {
                        stringResource(R.string.progress_format, progress.doneCount, progress.adhkar.size)
                    } else {
                        null
                    },
                )
            }
            itemsIndexed(progress.adhkar, key = { _, dhikr -> dhikr.id }) { index, dhikr ->
                val done = progress.isDone(dhikr)
                val current = !done && index == progress.firstOpenIndex
                AnisCard(
                    onClick = { onAction(SessionAction.OnDhikrClick(index)) },
                    frame = if (current) AnisColors.GoldFrameStrong else AnisColors.GoldFrameSoft,
                    icon = {
                        StarBadge(
                            number = localizedNumber(index + 1),
                            state = when {
                                done -> BadgeState.DONE
                                current -> BadgeState.CURRENT
                                else -> BadgeState.OPEN
                            },
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(R.string.count_format, progress.countOf(dhikr), dhikr.count),
                            color = if (done) AnisColors.Gold else AnisColors.Parchment,
                            maxLines = 1,
                        )
                    },
                    label = {
                        Text(
                            text = dhikr.text,
                            style = AnisType.DhikrInList,
                            color = if (done) AnisColors.Parchment else AnisColors.Ivory,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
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
