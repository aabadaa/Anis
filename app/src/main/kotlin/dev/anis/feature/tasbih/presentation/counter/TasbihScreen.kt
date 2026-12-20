package dev.anis.feature.tasbih.presentation.counter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.CounterSurface
import dev.anis.core.presentation.CountingSession
import dev.anis.core.presentation.LocalDimmed
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.ornament.BellGlyph
import dev.anis.core.presentation.ornament.MisbahaRing
import dev.anis.core.presentation.ornament.ResetGlyph
import dev.anis.core.presentation.rememberConfirmState
import dev.anis.core.presentation.rememberHaptics
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.BeadTints
import dev.anis.core.presentation.theme.anisCardColors
import dev.anis.core.presentation.theme.localizedNumber
import dev.anis.core.presentation.theme.outlined
import dev.anis.feature.tasbih.domain.TasbihState
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasbihRoot(
    onPickPhrase: () -> Unit,
    onPickBuzz: () -> Unit,
    viewModel: TasbihViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is TasbihEvent.Counted -> haptics.play(event.result)
        }
    }

    TasbihScreen(
        state = state,
        onAction = { action ->
            when (action) {
                TasbihAction.OnPhraseClick -> onPickPhrase()
                TasbihAction.OnBuzzClick -> onPickBuzz()
                else -> viewModel.onAction(action)
            }
        },
    )
}

/**
 * A free tasbih counter for the dhikr the person picked. An emerald misbaha fills once per round
 * (33 or 100 by default, or what they chose) and the watch vibrates at the end of each round.
 */
@Composable
fun TasbihScreen(
    state: TasbihState,
    onAction: (TasbihAction) -> Unit,
) {
    CountingSession(label = stringResource(R.string.tasbih)) {
        TasbihContent(state, onAction)
    }
}

/**
 * The phrase chip sits in the ring's opening under the clock; the count, the rounds line and two
 * small round buttons (buzz interval and reset) stay inside the beads on the smallest screens.
 */
@Composable
private fun TasbihContent(
    state: TasbihState,
    onAction: (TasbihAction) -> Unit,
) {
    val reset = rememberConfirmState()
    val dimmed = LocalDimmed.current

    ScreenScaffold { _ ->
        CounterSurface(
            onCount = { onAction(TasbihAction.OnCount) },
            onUndo = { onAction(TasbihAction.OnUndo) },
            gestureLabel = stringResource(R.string.count_action),
            modifier = Modifier.fillMaxSize(),
        ) { hint ->
            // With the round buzz off there is no round to show, so no ring: only the total.
            if (state.target > 0) {
                MisbahaRing(
                    count = state.count,
                    target = state.target,
                    tint = BeadTints.Emerald,
                    gapDegrees = 84f,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // Places are set for the smallest round screen (192 dp) and scale with the screen, so the
            // chip stays in the ring's opening and the buttons stay inside the beads.
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val unit = maxHeight.value / 192f
                fun at(dp: Int): Dp = (dp * unit).dp
                if (dimmed) {
                    // Only the words, in a soft grey: the chip and its frame stay dark.
                    Text(
                        text = state.phrase.text,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = at(26)).widthIn(max = at(116)),
                        style = AnisType.Phrase,
                        color = AnisColors.DimText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    CompactButton(
                        onClick = { onAction(TasbihAction.OnPhraseClick) },
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = at(21)).widthIn(max = at(116)),
                        colors = anisCardColors(),
                        border = BorderStroke(1.dp, AnisColors.Emerald.copy(alpha = 0.5f)),
                        label = {
                            Text(
                                text = state.phrase.text,
                                style = AnisType.Phrase,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
                Box(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = at(60)).height(at(52)),
                    contentAlignment = Alignment.Center,
                ) {
                    hint {
                        Text(
                            text = localizedNumber(state.count),
                            style = if (dimmed) AnisType.CountLarge.outlined() else AnisType.CountLarge.copy(brush = AnisColors.GoldLeaf),
                        )
                    }
                }
                Text(
                    text = when {
                        reset.armed -> stringResource(R.string.reset_confirm)
                        state.target > 0 -> pluralStringResource(
                            R.plurals.rounds_done,
                            state.count / state.target,
                            state.count / state.target,
                            state.target,
                        )
                        else -> stringResource(R.string.total_format, state.total)
                    },
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = at(113), start = at(16), end = at(16)),
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        reset.armed -> AnisColors.Coral
                        dimmed -> AnisColors.DimText
                        else -> AnisColors.Parchment
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // Hidden while dimmed, so a tap in the dark only counts.
                if (!dimmed) Row(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = at(131)),
                    horizontalArrangement = Arrangement.spacedBy(at(8)),
                ) {
                    RoundButton(
                        onClick = { onAction(TasbihAction.OnBuzzClick) },
                        description = buzzLabel(state.target),
                    ) {
                        BellGlyph(AnisColors.Emerald, Modifier.size(17.dp), crossed = state.target <= 0)
                    }
                    RoundButton(
                        onClick = { reset.click { onAction(TasbihAction.OnResetConfirmed) } },
                        description = stringResource(if (reset.armed) R.string.reset_confirm else R.string.reset),
                        armed = reset.armed,
                    ) {
                        ResetGlyph(if (reset.armed) AnisColors.CoralLight else AnisColors.Emerald, Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

/** A small round button with a drawn glyph; coral while a reset waits for its second tap. */
@Composable
private fun RoundButton(
    onClick: () -> Unit,
    description: String,
    armed: Boolean = false,
    glyph: @Composable () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp).semantics { contentDescription = description },
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (armed) AnisColors.CoralDeep else AnisColors.Ink,
            contentColor = if (armed) AnisColors.CoralLight else AnisColors.Emerald,
        ),
        border = BorderStroke(1.dp, if (armed) AnisColors.Coral else AnisColors.Emerald.copy(alpha = 0.45f)),
    ) {
        glyph()
    }
}

/** "Every 33", or "Buzz off" when the round buzz is off. */
@Composable
internal fun buzzLabel(target: Int): String =
    if (target > 0) stringResource(R.string.buzz_every_format, target) else stringResource(R.string.buzz_off)
