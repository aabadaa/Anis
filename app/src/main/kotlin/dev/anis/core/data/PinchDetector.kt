package dev.anis.core.data

import dev.anis.core.domain.Sensitivity
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Finds pinches in a stream of accelerometer samples.
 *
 * Each pinch sends a short, sharp jolt through the wrist. The jolt is the change between two
 * consecutive accelerometer vectors, which ignores gravity and slow arm movement. A jolt counts as
 * a tap when it stands well above the recent noise and the wrist is not turning fast, and has not
 * been moving the whole arm for [Config.settleMs]: the jolts that end an arm movement are not taps.
 *
 * In double mode, two taps 100 to 500 ms apart are one pinch. In single mode, every tap is one
 * pinch; the jolt of the fingers parting a moment later falls inside the rest time.
 */
class PinchDetector(private val config: Config) {

    data class Config(
        /** Smallest jolt, in m/s², that can be a tap. */
        val minJolt: Float,
        /** A tap must be this many times the recent noise. */
        val noiseRatio: Float = 4f,
        /** Above this wrist rotation, in rad/s, the arm is moving and taps are ignored. */
        val maxGyro: Float,
        /**
         * Above this wrist rotation, in rad/s, the whole arm is moving (a pinch itself turns the
         * wrist up to 2.6), and taps are ignored for [settleMs] after it.
         */
        val armGyro: Float = 4f,
        val settleMs: Long = 300,
        /** Jolts closer than this are one tap. */
        val refractoryMs: Long = 70,
        /** Taps needed for one pinch: 1 or 2. */
        val taps: Int,
        val minGapMs: Long = 100,
        val maxGapMs: Long = 500,
        /** Rest after a pinch so one gesture never counts twice. */
        val restMs: Long,
    )

    private var hasPrevious = false
    private var px = 0f
    private var py = 0f
    private var pz = 0f
    private var noise = 0f
    private var lastTapMs = Long.MIN_VALUE / 2
    private var pendingTapMs = Long.MIN_VALUE / 2
    private var restUntilMs = Long.MIN_VALUE / 2
    private var movingUntilMs = Long.MIN_VALUE / 2

    /** Feeds one sample; returns true when it completes a pinch. */
    fun onSample(timeMs: Long, x: Float, y: Float, z: Float, gyro: Float): Boolean {
        if (!hasPrevious) {
            px = x; py = y; pz = z; hasPrevious = true
            return false
        }
        val dx = x - px
        val dy = y - py
        val dz = z - pz
        px = x; py = y; pz = z
        val jolt = sqrt(dx * dx + dy * dy + dz * dz)

        if (gyro > config.armGyro) {
            movingUntilMs = timeMs + config.settleMs
            // A tap before the movement never pairs with one after it.
            pendingTapMs = Long.MIN_VALUE / 2
        }
        val isTap = jolt >= config.minJolt && jolt >= config.noiseRatio * noise &&
            gyro <= config.maxGyro && timeMs >= movingUntilMs
        // Taps don't raise the noise floor, or the second pinch would hide behind the first.
        if (!isTap) noise += (jolt - noise) * NOISE_SMOOTHING

        if (!isTap || timeMs < restUntilMs || timeMs - lastTapMs < config.refractoryMs) return false
        lastTapMs = timeMs

        if (config.taps == 1) return pinch(timeMs)
        val gap = timeMs - pendingTapMs
        return if (gap in config.minGapMs..config.maxGapMs) {
            pinch(timeMs)
        } else {
            pendingTapMs = timeMs
            false
        }
    }

    private fun pinch(timeMs: Long): Boolean {
        pendingTapMs = Long.MIN_VALUE / 2
        restUntilMs = timeMs + config.restMs
        return true
    }

    companion object {
        const val NOISE_SMOOTHING = 0.05f

        /**
         * Detector settings for one or two pinches at a sensitivity from [Sensitivity.MIN] (needs a
         * firm pinch) to [Sensitivity.MAX] (light pinches count). Recorded on a Galaxy Watch 8:
         * firm pinches jolt 8 to 14 m/s², light ones 1.5 to 4, and the wrist turns up to 2.6 rad/s
         * during a pinch but 4 to 11 during arm movement.
         */
        fun config(single: Boolean, sensitivity: Int): Config {
            val level = (sensitivity.coerceIn(Sensitivity.MIN, Sensitivity.MAX) - Sensitivity.MIN).toFloat() /
                (Sensitivity.MAX - Sensitivity.MIN)
            // A single tap must be firmer than each tap of a double, because one stray jolt is enough.
            val singleJolt = SINGLE_JOLT_FIRM * (SINGLE_JOLT_LIGHT / SINGLE_JOLT_FIRM).pow(level)
            return if (single) {
                Config(
                    minJolt = singleJolt,
                    noiseRatio = 7f - 3f * level,
                    maxGyro = 3f,
                    taps = 1,
                    // Long enough for the fingers parting, short enough for quick pinches in a row.
                    restMs = 350,
                )
            } else {
                // A short rest, so two double pinches in a row both count.
                Config(minJolt = singleJolt / 3f, maxGyro = 1.5f, taps = 2, restMs = 400)
            }
        }

        private const val SINGLE_JOLT_FIRM = 9f
        private const val SINGLE_JOLT_LIGHT = 1.5f
    }
}
