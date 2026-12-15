package dev.anis.core.data

import kotlin.math.sqrt

/**
 * Finds a double pinch in a stream of accelerometer samples.
 *
 * Each pinch sends a short, sharp jolt through the wrist. The jolt is the change between two
 * consecutive accelerometer vectors, which ignores gravity and slow arm movement. A jolt counts as
 * a tap when it stands well above the recent noise and the wrist is not turning; two taps close
 * together are a double pinch.
 */
class DoublePinchDetector(
    /** Smallest jolt, in m/s², that can be a tap. */
    private val minJolt: Float = 1.2f,
    /** A tap must be this many times the recent noise. */
    private val noiseRatio: Float = 4f,
    /** Above this wrist rotation, in rad/s, the arm is moving and taps are ignored. */
    private val maxGyro: Float = 1.5f,
    /** Jolts closer than this are one tap. */
    private val refractoryMs: Long = 70,
    private val minGapMs: Long = 100,
    private val maxGapMs: Long = 500,
    /** Rest after a double pinch so one gesture never counts twice. */
    private val restMs: Long = 600,
) {
    private var hasPrevious = false
    private var px = 0f
    private var py = 0f
    private var pz = 0f
    private var noise = 0f
    private var lastTapMs = Long.MIN_VALUE / 2
    private var pendingTapMs = Long.MIN_VALUE / 2
    private var restUntilMs = Long.MIN_VALUE / 2

    /** Feeds one sample; returns true when it completes a double pinch. */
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

        val isTap = jolt >= minJolt && jolt >= noiseRatio * noise && gyro <= maxGyro
        // Taps don't raise the noise floor, or the second pinch would hide behind the first.
        if (!isTap) noise += (jolt - noise) * NOISE_SMOOTHING

        if (!isTap || timeMs < restUntilMs || timeMs - lastTapMs < refractoryMs) return false
        lastTapMs = timeMs

        val gap = timeMs - pendingTapMs
        return if (gap in minGapMs..maxGapMs) {
            pendingTapMs = Long.MIN_VALUE / 2
            restUntilMs = timeMs + restMs
            true
        } else {
            pendingTapMs = timeMs
            false
        }
    }

    private companion object {
        const val NOISE_SMOOTHING = 0.05f
    }
}
