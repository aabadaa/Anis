package dev.anis.core.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.semantics.Role
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicator
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicatorState
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import kotlinx.coroutines.launch

/**
 * The whole counting area of a screen. One count comes from any of:
 * - a tap anywhere on it,
 * - the watch's primary one-handed gesture (double pinch on Pixel Watch; Wear OS 7 and newer,
 *   on watches whose maker has turned the gesture framework on; elsewhere it does nothing),
 * - one click of the bezel or crown clockwise. Anticlockwise takes one back through [onUndo].
 *
 * Every input goes through [onCount], so a future sensor-based pinch detector can plug in here.
 *
 * [content] gets a `hint` wrapper: put the big number inside it, and it briefly shows the animated
 * hand hint there when the pinch becomes available.
 */
@Composable
fun CounterSurface(
    onCount: () -> Unit,
    onUndo: () -> Unit,
    gestureLabel: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(hint: @Composable (@Composable () -> Unit) -> Unit) -> Unit,
) {
    val count by rememberUpdatedState(onCount)
    val undo by rememberUpdatedState(onUndo)

    val interactionSource = remember { MutableInteractionSource() }
    val gestureConfig = rememberOneHandedGestureConfiguration(action = OneHandedGestureAction.Primary)
    val indicatorState = remember { OneHandedGestureClickIndicatorState() }
    val scope = rememberCoroutineScope()

    val focusRequester = remember { FocusRequester() }
    val rotary = remember { RotaryStepper() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = modifier
            .onRotaryScrollEvent { event ->
                when (rotary.step(event.verticalScrollPixels)) {
                    1 -> count()
                    -1 -> undo()
                }
                true
            }
            .focusRequester(focusRequester)
            .focusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = gestureLabel,
                onClick = { count() },
            )
            .oneHandedGesture(
                gestureConfiguration = gestureConfig,
                interactionSource = interactionSource,
                onGestureLabel = gestureLabel,
                onGestureAvailable = { scope.launch { indicatorState.showIndicator() } },
                onGesture = { count() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        content { hinted ->
            OneHandedGestureClickIndicator(
                gestureConfiguration = gestureConfig,
                state = indicatorState,
            ) {
                hinted()
            }
        }
    }
}
