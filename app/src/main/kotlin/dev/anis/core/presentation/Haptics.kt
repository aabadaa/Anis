package dev.anis.core.presentation

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import dev.anis.core.domain.CountResult

/**
 * Vibrations for counting: a light tick per count, a strong pulse when a target is reached.
 * ViewModels decide whether vibration is on; this only plays.
 */
class Haptics(private val view: View, context: Context) {

    private val vibrator: Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    fun play(result: CountResult) {
        when (result) {
            CountResult.COUNTED -> vibrator.vibrate(tick)
            CountResult.TARGET_REACHED -> vibrator.vibrate(TARGET_PULSE)
            CountResult.NO_CHANGE -> view.performHapticFeedback(HapticFeedbackConstants.REJECT)
        }
    }

    // A short, light buzz from the vibrator itself. View haptic feedback (CLOCK_TICK) is
    // played by some watches (Galaxy Watch) as a segment too faint to feel.
    private val tick: VibrationEffect =
        if (vibrator.hasAmplitudeControl()) {
            VibrationEffect.createOneShot(TICK_MS, TICK_AMPLITUDE)
        } else {
            VibrationEffect.createOneShot(TICK_MS, VibrationEffect.DEFAULT_AMPLITUDE)
        }

    fun finished() {
        vibrator.vibrate(FINISHED_PULSE)
    }

    private companion object {
        const val TICK_MS = 30L
        const val TICK_AMPLITUDE = 160
        val TARGET_PULSE: VibrationEffect = VibrationEffect.createWaveform(longArrayOf(0, 120, 80, 120), -1)
        val FINISHED_PULSE: VibrationEffect =
            VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 200, 100, 300), -1)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    val context = LocalContext.current
    return remember(view, context) { Haptics(view, context) }
}
