package dev.anis.core.domain

import kotlinx.coroutines.flow.Flow

/** Double pinches noticed by the watch's motion sensors. Collecting turns the sensors on. */
interface PinchSensor {
    val doublePinches: Flow<Unit>
}
