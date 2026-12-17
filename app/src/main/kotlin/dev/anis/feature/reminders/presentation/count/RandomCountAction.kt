package dev.anis.feature.reminders.presentation.count

sealed interface RandomCountAction {
    /** One bezel or crown step, or a tap on − / +. Changes the shown number only. */
    data class OnStep(val delta: Int) : RandomCountAction

    /** Saves the shown number. */
    data object OnSave : RandomCountAction
}
