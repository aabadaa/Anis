package dev.anis.feature.settings.presentation.sensitivity

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.domain.PinchSensor
import dev.anis.core.domain.Sensitivity
import dev.anis.core.domain.Settings
import dev.anis.core.presentation.RotaryStepper
import dev.anis.core.presentation.ornament.SmallStar
import dev.anis.core.presentation.rememberHaptics
import dev.anis.core.domain.CountResult
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.localizedNumber
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * Pinch sensitivity, set with the bezel or crown (or − / +). The detector runs here too, at the
 * level shown, so each pinch flashes the star and ticks: the person can pinch and tune in one place.
 */
@Composable
fun PinchSensitivityRoot(
    viewModel: PinchSensitivityViewModel = koinViewModel(),
    pinchSensor: PinchSensor = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var felt by remember { mutableIntStateOf(0) }
    val haptics = rememberHaptics()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(state.singlePinch, state.pinchSensitivity, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            pinchSensor.pinches(state.singlePinch, state.pinchSensitivity).collect {
                felt++
                haptics.play(CountResult.COUNTED)
            }
        }
    }
    PinchSensitivityScreen(state = state, felt = felt, onAction = viewModel::onAction)
}

@Composable
fun PinchSensitivityScreen(
    state: Settings,
    felt: Int,
    onAction: (PinchSensitivityAction) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val rotary = remember { RotaryStepper() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // The star flashes for each pinch felt, then fades.
    val flash = remember { Animatable(0f) }
    LaunchedEffect(felt) {
        if (felt > 0) {
            flash.snapTo(1f)
            flash.animateTo(0f)
        }
    }

    ScreenScaffold {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onRotaryScrollEvent { event ->
                    val step = rotary.step(event.verticalScrollPixels)
                    if (step != 0) onAction(PinchSensitivityAction.OnStep(step))
                    true
                }
                .focusRequester(focusRequester)
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, end = 30.dp, top = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.pinch_sensitivity),
                    style = MaterialTheme.typography.titleSmall,
                    color = AnisColors.Gold,
                    textAlign = TextAlign.Center,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    StepButton(
                        onClick = { onAction(PinchSensitivityAction.OnStep(-1)) },
                        description = stringResource(R.string.pinch_firmer),
                        plus = false,
                    )
                    Text(
                        text = localizedNumber(state.pinchSensitivity),
                        style = AnisType.CountLarge,
                        color = AnisColors.Ivory,
                    )
                    StepButton(
                        onClick = { onAction(PinchSensitivityAction.OnStep(1)) },
                        description = stringResource(R.string.pinch_lighter),
                        plus = true,
                    )
                }
                LevelBeads(level = state.pinchSensitivity)
                Box(contentAlignment = Alignment.Center) {
                    SmallStar(Modifier.size(18.dp).alpha(0.15f + 0.85f * flash.value), AnisColors.GoldLight)
                }
                Text(
                    text = stringResource(
                        if (state.singlePinch) R.string.pinch_test_single else R.string.pinch_test_double,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = AnisColors.Parchment,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Nine beads, lit up to the current level, like a short misbaha. */
@Composable
private fun LevelBeads(level: Int) {
    val count = Sensitivity.MAX - Sensitivity.MIN + 1
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(width = 120.dp, height = 10.dp)) {
        val gap = size.width / count
        val radius = 3.dp.toPx()
        for (i in 0 until count) {
            val lit = i < level - Sensitivity.MIN + 1
            drawCircle(
                color = if (lit) AnisColors.Gold else AnisColors.BronzeDeep,
                radius = radius,
                center = Offset(gap * (if (rtl) count - i - 0.5f else i + 0.5f), size.height / 2),
            )
        }
    }
}

@Composable
private fun StepButton(onClick: () -> Unit, description: String, plus: Boolean) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp).semantics { contentDescription = description },
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = AnisColors.Ink,
            contentColor = AnisColors.Gold,
        ),
        border = BorderStroke(1.dp, AnisColors.Gold.copy(alpha = 0.45f)),
    ) {
        Canvas(Modifier.size(12.dp)) {
            val stroke = 2.dp.toPx()
            val mid = size.height / 2
            drawLine(AnisColors.Gold, Offset(0f, mid), Offset(size.width, mid), stroke)
            if (plus) drawLine(AnisColors.Gold, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke)
        }
    }
}
