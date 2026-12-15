package dev.anis.core.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicator
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicatorState
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import dev.anis.core.domain.PinchSensor
import dev.anis.core.domain.SettingsRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * The whole counting area of a screen. One count comes from any of:
 * - a tap anywhere on it,
 * - the watch's primary one-handed gesture (double pinch on Pixel Watch; Wear OS 7 and newer,
 *   on watches whose maker has turned the gesture framework on; elsewhere it does nothing),
 * - one click of the bezel or crown clockwise. Anticlockwise takes one back through [onUndo].
 *
 * - a double pinch noticed by the motion sensors, on watches without that gesture framework
 *   (such as Galaxy Watch). The sensors run only while the screen is resumed.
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

    // Watches without the gesture framework (such as Galaxy Watch) get the pinch from the motion
    // sensors instead, but only while the screen is in front. It stops once the framework says
    // its own gesture is available, so a pinch never counts twice.
    // The "Single pinch" and "Pinch sensitivity" settings tune the detector.
    val pinchSensor = koinInject<PinchSensor>()
    val settingsRepository = koinInject<SettingsRepository>()
    val pinchMode by remember { settingsRepository.settings.map { it.singlePinch to it.pinchSensitivity } }
        .collectAsStateWithLifecycle(initialValue = null)
    var platformGesture by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(platformGesture, pinchMode, lifecycle) {
        val (single, sensitivity) = pinchMode ?: return@LaunchedEffect
        if (!platformGesture) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                pinchSensor.pinches(single, sensitivity).collect { count() }
            }
        }
    }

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
                onGestureAvailable = {
                    platformGesture = true
                    scope.launch { indicatorState.showIndicator() }
                },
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
