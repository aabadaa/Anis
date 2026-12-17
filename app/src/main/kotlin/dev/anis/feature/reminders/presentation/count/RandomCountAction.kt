package dev.anis.feature.reminders.presentation.count

sealed interface RandomCountAction {
    /** One bezel or crown step, or a tap on − / +. */
    data class OnStep(val delta: Int) : RandomCountAction
}
