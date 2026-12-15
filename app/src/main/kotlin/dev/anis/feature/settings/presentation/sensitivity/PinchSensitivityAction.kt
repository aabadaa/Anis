package dev.anis.feature.settings.presentation.sensitivity

sealed interface PinchSensitivityAction {
    /** One bezel or crown step, or a tap on − / +: +1 more sensitive, −1 firmer. */
    data class OnStep(val delta: Int) : PinchSensitivityAction
}
