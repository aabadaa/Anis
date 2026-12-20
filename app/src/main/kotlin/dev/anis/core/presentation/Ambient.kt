package dev.anis.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The watch's ambient mode, as the activity hears it. With the watch's Always On Display on,
 * covering the screen with a palm (or the screen timing out) puts Anis in ambient instead of
 * turning the screen off. A counting screen then shows its dimmed outline look; any other screen
 * shows nothing, so no bright pixels stay lit.
 */
@Stable
class AmbientState(private val ambient: State<Boolean>) {
    val isAmbient: Boolean get() = ambient.value

    private val countingScreens: MutableIntState = mutableIntStateOf(0)

    /** True while a counting screen is open, so ambient shows it rather than a black screen. */
    val counting: Boolean get() = countingScreens.intValue > 0

    /** Marks a counting screen as open while it is in the composition. */
    @Composable
    fun CountingScreenOpen() {
        DisposableEffect(Unit) {
            countingScreens.intValue++
            onDispose { countingScreens.intValue-- }
        }
    }
}

val LocalAmbient = staticCompositionLocalOf<AmbientState?> { null }
