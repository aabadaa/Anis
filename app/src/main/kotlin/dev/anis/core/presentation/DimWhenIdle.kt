package dev.anis.core.presentation

import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onPreRotaryScrollEvent
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay

/** True while a counting screen is dimmed after a quiet spell: draw outlines in soft colours, and no buttons. */
val LocalDimmed = compositionLocalOf { false }

/**
 * Dims a counting screen after [timeoutMillis] without a touch or a bezel or crown turn, to save
 * battery while the screen is kept on. It lowers the window's brightness and tells [content],
 * through [LocalDimmed], to draw its outline look. A touch or a turn brightens it again and still
 * reaches [content], so it counts as usual; a pinch counts without brightening it.
 * It starts bright each time the screen comes back to the front, and is always dimmed in the
 * watch's ambient mode ([LocalAmbient]).
 */
@Composable
fun DimWhenIdle(
    timeoutMillis: Long = DIM_AFTER_MILLIS,
    content: @Composable () -> Unit,
) {
    val ambient = LocalAmbient.current
    ambient?.CountingScreenOpen()
    val inAmbient = ambient?.isAmbient == true
    var wakes by remember { mutableIntStateOf(0) }
    var dimmed by remember { mutableStateOf(false) }
    // Back from ambient (the palm lifted, or a tap): bright again for a fresh 5 seconds.
    LaunchedEffect(inAmbient) { if (!inAmbient) wakes++ }
    LaunchedEffect(wakes) {
        dimmed = false
        delay(timeoutMillis)
        dimmed = true
    }
    LifecycleResumeEffect(Unit) {
        wakes++
        onPauseOrDispose { }
    }
    // In ambient the system sets the brightness itself.
    DimWindow(dimmed && !inAmbient)

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Watches every touch on its way down, without taking it from the counter or a button.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) wakes++
                    }
                }
            }
            .onPreRotaryScrollEvent {
                wakes++
                false
            },
    ) {
        CompositionLocalProvider(LocalDimmed provides (dimmed || inAmbient)) { content() }
    }
}

/** Lowers the window's brightness while [dimmed], never above the person's own setting. */
@Composable
private fun DimWindow(dimmed: Boolean) {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window, dimmed) {
        if (dimmed) window.setBrightness(dimLevel(window.context))
        onDispose { window.setBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) }
    }
}

private fun android.view.Window.setBrightness(level: Float) {
    attributes = attributes.apply { screenBrightness = level }
}

/** [DIM_BRIGHTNESS], or half the person's brightness when theirs is already lower. */
private fun dimLevel(context: android.content.Context): Float {
    val own = runCatching {
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f
    }.getOrDefault(1f)
    return minOf(DIM_BRIGHTNESS, own / 2f).coerceAtLeast(MIN_BRIGHTNESS)
}

const val DIM_AFTER_MILLIS = 5_000L
private const val DIM_BRIGHTNESS = 0.15f
private const val MIN_BRIGHTNESS = 0.02f
