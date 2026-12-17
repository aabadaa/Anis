package dev.anis.feature.reminders.presentation.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.domain.ReminderSettings
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * How many random dhikr reminders a day. The bezel changes the number shown ([state], null until
 * the saved one is read); nothing is kept until Save.
 */
class RandomCountViewModel(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow<Int?>(null)
    val state: StateFlow<Int?> = _state.asStateFlow()

    private val _events = Channel<RandomCountEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch { _state.value = repository.settings.first().randomPerDay }
    }

    fun onAction(action: RandomCountAction) {
        when (action) {
            is RandomCountAction.OnStep -> _state.update { count ->
                count?.let { (it + action.delta).coerceIn(ReminderSettings.MIN_PER_DAY, ReminderSettings.MAX_PER_DAY) }
            }
            RandomCountAction.OnSave -> viewModelScope.launch {
                val count = _state.value ?: return@launch
                scheduler.schedule(repository.update { it.copy(randomPerDay = count) })
                _events.send(RandomCountEvent.Saved)
            }
        }
    }
}
