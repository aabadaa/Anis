package dev.anis.feature.adhkar.presentation.counter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.CounterSurface
import dev.anis.core.presentation.CountingSession
import dev.anis.core.presentation.LocalDimmed
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.fadingEdges
import dev.anis.core.presentation.ornament.MisbahaRing
import dev.anis.core.presentation.ornament.SessionMedallion
import dev.anis.core.presentation.ornament.khatamPath
import dev.anis.core.presentation.rememberHaptics
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.BeadTint
import dev.anis.core.presentation.theme.anisGoldButtonColors
import dev.anis.core.presentation.theme.localizedNumber
import dev.anis.core.presentation.theme.outlined
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.beadTint
import dev.anis.feature.adhkar.presentation.doneSubtitleRes
import dev.anis.feature.adhkar.presentation.titleRes
import org.koin.androidx.compose.koinViewModel

@Composable
fun DhikrCounterRoot(
    onClose: () -> Unit,
    viewModel: DhikrCounterViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DhikrCounterEvent.Counted -> haptics.play(event.result)
            DhikrCounterEvent.SessionFinished -> haptics.finished()
        }
    }

    DhikrCounterScreen(
        state = state,
        onAction = { action ->
            when (action) {
                DhikrCounterAction.OnCloseClick -> onClose()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@Composable
fun DhikrCounterScreen(
    state: DhikrCounterState,
    onAction: (DhikrCounterAction) -> Unit,
) {
    CountingSession(label = stringResource(state.progress.session.titleRes())) {
        DhikrCounterContent(state, onAction)
    }
}

/**
 * One dhikr at a time: a misbaha of the session's stone round the edge, one bead per count, the
 * position at the top, the dhikr in Amiri in the middle, and the gilded count below.
 */
@Composable
private fun DhikrCounterContent(
    state: DhikrCounterState,
    onAction: (DhikrCounterAction) -> Unit,
) {
    val session = state.progress.session
    if (state.finished) {
        FinishedContent(session = session, onClose = { onAction(DhikrCounterAction.OnCloseClick) })
        return
    }
    val dhikr = state.dhikr ?: return
    val tint = session.beadTint
    val dimmed = LocalDimmed.current

    ScreenScaffold { _ ->
        CounterSurface(
            onCount = { onAction(DhikrCounterAction.OnCount) },
            onUndo = { onAction(DhikrCounterAction.OnUndo) },
            gestureLabel = stringResource(R.string.count_action),
            modifier = Modifier.fillMaxSize(),
        ) { hint ->
            key(dhikr.id) {
                MisbahaRing(count = state.count, target = dhikr.count, tint = tint, modifier = Modifier.fillMaxSize())
            }
            Text(
                text = stringResource(R.string.position_format, state.index + 1, state.total),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 25.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (dimmed) AnisColors.DimText else AnisColors.Parchment,
            )
            AnimatedContent(
                targetState = dhikr,
                modifier = Modifier.fillMaxSize().padding(start = 22.dp, end = 22.dp, top = 44.dp, bottom = 59.dp),
                transitionSpec = {
                    (fadeIn(tween(320, delayMillis = 80)) + scaleIn(tween(320, delayMillis = 80), initialScale = 0.95f)) togetherWith
                        fadeOut(tween(120))
                },
                contentKey = { it.id },
                label = "dhikr",
            ) { shown ->
                DhikrText(shown.text, if (dimmed) AnisColors.DimText else AnisColors.Ivory)
            }
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp).height(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                hint { CountLabel(count = state.count, target = dhikr.count, tint = tint) }
            }
        }
    }
}

/** The dhikr itself, centred when short and scrolling with soft edges when long. */
@Composable
private fun DhikrText(text: String, color: Color) {
    val scroll = rememberScrollState()
    Box(
        modifier = Modifier.fillMaxSize().fadingEdges(scroll).verticalScroll(scroll),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(vertical = 4.dp),
            style = AnisType.Dhikr,
            color = color,
        )
    }
}

/** "3 / 7" with the count gilded. It swells as it changes, and a khatam blooms behind it at the target. */
@Composable
private fun CountLabel(count: Int, target: Int, tint: BeadTint) {
    val dimmed = LocalDimmed.current
    val bloom by animateFloatAsState(
        targetValue = if (count >= target) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "bloom",
    )
    val pop = remember { Animatable(1f) }
    var shownCount by remember { mutableIntStateOf(count) }
    LaunchedEffect(count) {
        if (count != shownCount) {
            shownCount = count
            pop.snapTo(1.14f)
            pop.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
    }
    Box(contentAlignment = Alignment.Center) {
        if (bloom > 0f && !dimmed) {
            Canvas(
                Modifier
                    .size(58.dp)
                    .graphicsLayer {
                        val scale = 0.2f + 0.8f * bloom
                        scaleX = scale
                        scaleY = scale
                        rotationZ = -45f * (1f - bloom)
                        alpha = bloom
                    },
            ) {
                val r = size.minDimension / 2
                val star = khatamPath(center, r)
                drawPath(star, Brush.radialGradient(listOf(tint.light.copy(alpha = 0.42f), tint.base.copy(alpha = 0.05f)), center, r))
                drawPath(star, tint.base, style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
            }
        }
        Row {
            Text(
                text = localizedNumber(count),
                modifier = Modifier
                    .alignByBaseline()
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    },
                style = if (dimmed) AnisType.Count.outlined() else AnisType.Count.copy(brush = AnisColors.GoldLeaf),
            )
            Text(
                text = "/ " + localizedNumber(target),
                modifier = Modifier.alignByBaseline().padding(start = 4.dp),
                style = AnisType.CountTarget,
                color = if (dimmed) AnisColors.DimText else AnisColors.Parchment,
            )
        }
    }
}

/** The end of a session: the session's medallion unfolds over تقبّل الله, with a gold Back button. */
@Composable
private fun FinishedContent(session: Session, onClose: () -> Unit) {
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        appear.animateTo(1f, tween(1200, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)))
    }
    ScreenScaffold { _ ->
        Box(Modifier.fillMaxSize()) {
            // Centred in the space above the edge button.
            Column(
                modifier = Modifier.fillMaxSize().padding(top = 18.dp, bottom = 50.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                SessionMedallion(
                    evening = session == Session.EVENING,
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            val scale = 0.2f + 0.8f * appear.value
                            scaleX = scale
                            scaleY = scale
                            rotationZ = -45f * (1f - appear.value)
                            alpha = appear.value
                        },
                )
                Text(
                    text = stringResource(R.string.blessing),
                    style = AnisType.Blessing.copy(brush = AnisColors.GoldLeaf),
                )
                Text(
                    text = stringResource(session.doneSubtitleRes()),
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = AnisColors.Parchment,
                    textAlign = TextAlign.Center,
                )
            }
            EdgeButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.BottomCenter),
                buttonSize = EdgeButtonSize.ExtraSmall,
                colors = anisGoldButtonColors(),
            ) {
                Text(stringResource(R.string.back))
            }
        }
    }
}
