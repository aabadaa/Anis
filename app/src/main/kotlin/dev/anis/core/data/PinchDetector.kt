package dev.anis.core.data

import dev.anis.core.domain.Sensitivity
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Finds pinches in a stream of accelerometer samples.
 *
 * Each pinch sends a short, sharp jolt through the wrist. The jolt is the change between two
 * consecutive accelerometer vectors, which ignores gravity and slow arm movement. A jolt counts as
 * a tap when it is:
 * - firm, but not a knock ([Config.minJolt] to [Config.maxJolt]);
 * - sharp: many times the average jolt in the 40 to 200 ms around it ([Config.sharpness]);
 * - alone: well above any other jolt within 200 ms ([Config.isolation]);
 * - steady: the wrist turns gently around it ([Config.maxGyro]) and was not just swinging
 *   ([Config.maxGyroBefore]).
 * Arm movement makes blunt jolts while the wrist turns fast, so it fails these tests.
 *
 * To see the 200 ms after a jolt, each tap is decided [LOOK_AHEAD_MS] after it happens, so a
 * pinch is reported that much later.
 *
 * In double mode, two taps 100 to 500 ms apart are one pinch, unless the arm swung between them.
 * In single mode, every tap is one pinch; the jolt of the fingers parting a moment later falls
 * inside the rest time.
 */
class PinchDetector(private val config: Config) {

    data class Config(
        /** Smallest jolt, in m/s², that can be a tap. */
        val minJolt: Float,
        /** Larger jolts are knocks, not pinches. */
        val maxJolt: Float = 20f,
        /** A tap must be this many times the average jolt around it. */
        val sharpness: Float = 6f,
        /** A tap must be this many times the largest other jolt around it. */
        val isolation: Float = 1.8f,
        /** Most wrist rotation, in rad/s, within 150 ms of a tap. */
        val maxGyro: Float = 3f,
        /** Most wrist rotation, in rad/s, in the 300 ms before a tap: more is the arm moving. */
        val maxGyroBefore: Float = 3.5f,
        /** Jolts closer than this are one tap. */
        val refractoryMs: Long = 70,
        /** Taps needed for one pinch: 1 or 2. */
        val taps: Int,
        val minGapMs: Long = 100,
        val maxGapMs: Long = 500,
        /** Rest after a pinch so one gesture never counts twice. */
        val restMs: Long,
    )

    private class Sample(val timeMs: Long, val jolt: Float, val gyro: Float)

    private val samples = ArrayDeque<Sample>()
    /** The oldest sample not yet decided. */
    private var next = 0
    private var hasPrevious = false
    private var px = 0f
    private var py = 0f
    private var pz = 0f
    private var lastTapMs = Long.MIN_VALUE / 2
    private var pendingTapMs = Long.MIN_VALUE / 2
    private var restUntilMs = Long.MIN_VALUE / 2

    /** Feeds one sample; returns true when it completes a pinch, [LOOK_AHEAD_MS] after it happened. */
    fun onSample(timeMs: Long, x: Float, y: Float, z: Float, gyro: Float): Boolean {
        if (!hasPrevious) {
            px = x; py = y; pz = z; hasPrevious = true
            return false
        }
        val dx = x - px
        val dy = y - py
        val dz = z - pz
        px = x; py = y; pz = z
        samples.addLast(Sample(timeMs, sqrt(dx * dx + dy * dy + dz * dz), gyro))

        var pinched = false
        while (next < samples.size && timeMs - samples[next].timeMs >= LOOK_AHEAD_MS) {
            if (decide(next)) pinched = true
            next++
        }
        while (samples.isNotEmpty() && samples.first().timeMs < timeMs - HISTORY_MS) {
            samples.removeFirst()
            next--
        }
        return pinched
    }

    private fun decide(index: Int): Boolean {
        val tap = samples[index]
        if (!isTap(index)) return false
        if (tap.timeMs < restUntilMs || tap.timeMs - lastTapMs < config.refractoryMs) return false
        lastTapMs = tap.timeMs

        if (config.taps == 1) return pinch(tap.timeMs)
        val gap = tap.timeMs - pendingTapMs
        return if (gap in config.minGapMs..config.maxGapMs && !armMovedBetween(pendingTapMs, tap.timeMs)) {
            pinch(tap.timeMs)
        } else {
            pendingTapMs = tap.timeMs
            false
        }
    }

    private fun isTap(index: Int): Boolean {
        val tap = samples[index]
        if (tap.jolt < config.minJolt || tap.jolt > config.maxJolt) return false
        // The peak of its jolt, not the rise or fall of it.
        if (index > 0 && samples[index - 1].jolt > tap.jolt) return false
        if (index < samples.size - 1 && samples[index + 1].jolt > tap.jolt) return false

        var sum = 0f
        var count = 0
        var largest = 0f
        var gyroAround = 0f
        var gyroBefore = 0f
        for (s in samples) {
            val dt = s.timeMs - tap.timeMs
            if (abs(dt) in NEAR_MS..AROUND_MS) {
                sum += s.jolt
                count++
                largest = max(largest, s.jolt)
            }
            if (abs(dt) <= GYRO_AROUND_MS) gyroAround = max(gyroAround, s.gyro)
            if (dt in -GYRO_BEFORE_FROM_MS..-GYRO_BEFORE_TO_MS) gyroBefore = max(gyroBefore, s.gyro)
        }
        val average = if (count > 0) sum / count else 0f
        return tap.jolt >= config.sharpness * max(average, FLOOR) &&
            tap.jolt >= config.isolation * max(largest, FLOOR) &&
            gyroAround <= config.maxGyro &&
            gyroBefore <= config.maxGyroBefore
    }

    private fun armMovedBetween(fromMs: Long, toMs: Long): Boolean =
        samples.any { it.timeMs in fromMs..toMs && it.gyro > config.maxGyroBefore }

    private fun pinch(timeMs: Long): Boolean {
        pendingTapMs = Long.MIN_VALUE / 2
        restUntilMs = timeMs + config.restMs
        return true
    }

    companion object {
        /** How long after a jolt it is decided. */
        const val LOOK_AHEAD_MS = 200L
        /** Samples kept: enough to look 300 ms before a tap, and back to the first of a double. */
        private const val HISTORY_MS = 800L
        /** Jolts this close to a tap are part of it. */
        private const val NEAR_MS = 40L
        private const val AROUND_MS = 200L
        private const val GYRO_AROUND_MS = 150L
        private const val GYRO_BEFORE_FROM_MS = 300L
        private const val GYRO_BEFORE_TO_MS = 50L
        /** Keeps a perfectly still recording from dividing by nothing. */
        private const val FLOOR = 0.01f

        /**
         * Detector settings for one or two pinches at a sensitivity from [Sensitivity.MIN] (needs a
         * firm pinch) to [Sensitivity.MAX] (light pinches count).
         *
         * Recorded on a Galaxy Watch 7 at about 100 samples a second, with a still arm: pinches
         * jolt 2.3 to 5 m/s², 6 to 13 times the jolt around them and at least 1.9 times any other
         * within 200 ms, while the wrist turns under 1 rad/s. Arm movement jolts up to 6.5 but only
         * 2 to 3 times the jolt around it, with the wrist turning 2 to 7 rad/s. Walking jolts 2 to
         * 3 at each step with the wrist turning 1.5 to 3.5, and a step can look like a pinch.
         */
        fun config(single: Boolean, sensitivity: Int): Config {
            val level = (sensitivity.coerceIn(Sensitivity.MIN, Sensitivity.MAX) - Sensitivity.MIN).toFloat() /
                (Sensitivity.MAX - Sensitivity.MIN)
            // About 4 at the firmest, 2.2 at 6, 1.5 at the lightest.
            val minJolt = JOLT_FIRM * (JOLT_LIGHT / JOLT_FIRM).pow(level)
            return if (single) {
                // Long enough for the fingers parting, short enough for quick pinches in a row.
                Config(minJolt = minJolt, taps = 1, restMs = 350)
            } else {
                // Each tap of a double may be lighter, since two of them must line up.
                // A short rest, so two double pinches in a row both count.
                Config(minJolt = minJolt * 0.7f, sharpness = 5f, taps = 2, restMs = 400)
            }
        }

        private const val JOLT_FIRM = 4f
        private const val JOLT_LIGHT = 1.5f
    }
}
