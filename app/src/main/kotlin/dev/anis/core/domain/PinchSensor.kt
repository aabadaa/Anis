package dev.anis.core.domain

import kotlinx.coroutines.flow.Flow

/** Pinches noticed by the watch's motion sensors. Collecting turns the sensors on. */
interface PinchSensor {
    /**
     * Emits once per single pinch when [single] is true, otherwise once per double pinch, at a
     * [sensitivity] between [Sensitivity.MIN] and [Sensitivity.MAX].
     */
    fun pinches(single: Boolean, sensitivity: Int): Flow<Unit>
}
