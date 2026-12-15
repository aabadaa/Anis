package dev.anis.feature.adhkar.presentation.counter

import dev.anis.core.domain.CountResult

/** Vibrations to play. Only sent while vibration is on in settings. */
sealed interface DhikrCounterEvent {
    data class Counted(val result: CountResult) : DhikrCounterEvent
    data object SessionFinished : DhikrCounterEvent
}
