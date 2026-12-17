package dev.anis.feature.reminders.domain

import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    val settings: Flow<ReminderSettings>

    /** Saves [change] applied to the current settings and returns the result. */
    suspend fun update(change: (ReminderSettings) -> ReminderSettings): ReminderSettings
}
