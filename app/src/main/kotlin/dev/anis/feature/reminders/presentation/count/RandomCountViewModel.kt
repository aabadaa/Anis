package dev.anis.feature.reminders.presentation.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.domain.ReminderSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** How many random dhikr reminders a day. The state is that number. */
class RandomCountViewModel(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    val state: StateFlow<Int> = repository.settings.map { it.randomPerDay }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderSettings.DEFAULT_PER_DAY)

    fun onAction(action: RandomCountAction) {
        when (action) {
            is RandomCountAction.OnStep -> viewModelScope.launch {
                val settings = repository.update {
                    val count = (it.randomPerDay + action.delta)
                        .coerceIn(ReminderSettings.MIN_PER_DAY, ReminderSettings.MAX_PER_DAY)
                    it.copy(randomPerDay = count)
                }
                scheduler.schedule(settings)
            }
        }
    }
}
