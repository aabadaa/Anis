package dev.anis.feature.reminders.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import dev.anis.feature.reminders.domain.Reminder
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.feature.reminders.presentation.count.RandomCountAction
import dev.anis.feature.reminders.presentation.count.RandomCountViewModel
import dev.anis.testing.FakeReminderRepository
import dev.anis.testing.FakeReminderScheduler
import dev.anis.testing.MainDispatcherExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class RemindersViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    @Test
    fun `turning a reminder on saves it and sets the alarms`() {
        val repository = FakeReminderRepository()
        val scheduler = FakeReminderScheduler()
        val vm = RemindersViewModel(repository, scheduler)

        vm.onAction(RemindersAction.OnToggle(Reminder.MORNING, true))

        assertThat(repository.flow.value.morning).isTrue()
        assertThat(repository.flow.value.evening).isFalse()
        assertThat(scheduler.scheduled.last()).isEqualTo(repository.flow.value)
    }

    @Test
    fun `random count stays between 1 and 10 and is kept only on save`() {
        val repository = FakeReminderRepository(ReminderSettings(randomPerDay = 10))
        val scheduler = FakeReminderScheduler()
        val vm = RandomCountViewModel(repository, scheduler)

        vm.onAction(RandomCountAction.OnStep(1))
        assertThat(vm.state.value).isEqualTo(10)

        vm.onAction(RandomCountAction.OnStep(-1))
        vm.onAction(RandomCountAction.OnStep(-1))
        assertThat(vm.state.value).isEqualTo(8)
        assertThat(repository.flow.value.randomPerDay).isEqualTo(10)

        vm.onAction(RandomCountAction.OnSave)
        assertThat(repository.flow.value.randomPerDay).isEqualTo(8)
        assertThat(scheduler.scheduled.last().randomPerDay).isEqualTo(8)
    }
}
