package dev.anis.feature.reminders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.reminders.domain.Reminder
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.domain.ReminderSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The screen state is the domain [ReminderSettings]. Every change sets the alarms again. */
class RemindersViewModel(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    val state: StateFlow<ReminderSettings> =
        repository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderSettings())

    fun onAction(action: RemindersAction) {
        when (action) {
            is RemindersAction.OnToggle -> viewModelScope.launch {
                val settings = repository.update {
                    when (action.reminder) {
                        Reminder.MORNING -> it.copy(morning = action.on)
                        Reminder.EVENING -> it.copy(evening = action.on)
                        Reminder.RANDOM -> it.copy(random = action.on)
                    }
                }
                scheduler.schedule(settings)
            }
        }
    }
}
