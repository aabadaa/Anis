package dev.anis.core.presentation

import kotlin.math.abs

/**
 * Turns rotary scroll pixels into single steps. A Galaxy Watch bezel click and a crown turn both
 * arrive as scroll pixels; [threshold] pixels in one direction make one step.
 */
internal class RotaryStepper(private val threshold: Float = 48f) {
    private var accumulated = 0f

    /** Returns 1 for a clockwise step, -1 for anticlockwise, 0 for none yet. */
    fun step(pixels: Float): Int {
        // A change of direction starts a fresh step, so one bezel click never counts both ways.
        if (accumulated != 0f && (accumulated > 0f) != (pixels > 0f)) accumulated = 0f
        accumulated += pixels
        return if (abs(accumulated) >= threshold) {
            val direction = if (accumulated > 0f) 1 else -1
            accumulated = 0f
            direction
        } else {
            0
        }
    }
}
