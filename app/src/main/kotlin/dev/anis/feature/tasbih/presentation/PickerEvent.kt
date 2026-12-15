package dev.anis.feature.tasbih.presentation

/** Sent by the tasbih pickers once the choice is saved. */
sealed interface PickerEvent {
    data object Done : PickerEvent
}
