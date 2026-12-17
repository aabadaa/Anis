package dev.anis.feature.reminders.presentation.time

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.feature.reminders.domain.ReminderTimeField
import dev.anis.feature.reminders.presentation.ReminderNavArgs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalTime

/** Sets one reminder time, named by the route's field. [time] is null until the saved time is read. */
class ReminderTimeViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    val field: ReminderTimeField =
        ReminderTimeField.valueOf(savedStateHandle.get<String>(ReminderNavArgs.FIELD) ?: ReminderTimeField.MORNING.name)

    suspend fun current(): LocalTime = field.of(repository.settings.first())

    fun onPicked(time: LocalTime, then: () -> Unit) {
        viewModelScope.launch {
            val settings = repository.update { field.set(it, time) }
            scheduler.schedule(settings)
            then()
        }
    }

    private fun ReminderTimeField.of(settings: ReminderSettings): LocalTime = when (this) {
        ReminderTimeField.MORNING -> settings.morningTime
        ReminderTimeField.EVENING -> settings.eveningTime
        ReminderTimeField.RANDOM_FROM -> settings.randomFrom
        ReminderTimeField.RANDOM_TO -> settings.randomTo
    }

    private fun ReminderTimeField.set(settings: ReminderSettings, time: LocalTime): ReminderSettings = when (this) {
        ReminderTimeField.MORNING -> settings.copy(morningTime = time)
        ReminderTimeField.EVENING -> settings.copy(eveningTime = time)
        ReminderTimeField.RANDOM_FROM -> settings.copy(randomFrom = time)
        ReminderTimeField.RANDOM_TO -> settings.copy(randomTo = time)
    }
}
