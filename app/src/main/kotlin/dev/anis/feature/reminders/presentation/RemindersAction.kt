package dev.anis.feature.reminders.presentation

import dev.anis.feature.reminders.domain.Reminder

sealed interface RemindersAction {
    data class OnToggle(val reminder: Reminder, val on: Boolean) : RemindersAction
}
