package dev.anis.feature.tasbih.presentation.counter

import dev.anis.core.domain.CountResult

/** Vibrations to play. Only sent while vibration is on in settings. */
sealed interface TasbihEvent {
    data class Counted(val result: CountResult) : TasbihEvent
}
