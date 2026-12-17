package dev.anis.feature.reminders.domain

/** Sets the next alarm of each reminder that is on and cancels the others. */
fun interface ReminderScheduler {
    fun schedule(settings: ReminderSettings)
}
