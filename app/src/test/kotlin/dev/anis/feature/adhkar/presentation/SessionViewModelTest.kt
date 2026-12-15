package dev.anis.feature.adhkar.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.Period
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.session.SessionAction
import dev.anis.feature.adhkar.presentation.session.SessionViewModel
import dev.anis.testing.FakeAdhkarRepository
import dev.anis.testing.FakeSessionProgressRepository
import dev.anis.testing.MainDispatcherExtension
import dev.anis.testing.dhikr
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class SessionViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    private val progress = FakeSessionProgressRepository()
    private val adhkar = FakeAdhkarRepository(listOf(dhikr(1, 1, Period.EVENING), dhikr(2, 3), dhikr(3, 1, Period.MORNING)))

    private fun viewModel() = SessionViewModel(
        SavedStateHandle(mapOf(AdhkarNavArgs.SESSION to Session.EVENING.name)),
        ObserveSessionProgress(adhkar, progress),
        progress,
    )

    @Test
    fun `shows the session from navigation with its counts`() = runTest(main.dispatcher) {
        progress.set(Session.EVENING, mapOf(1 to 1))
        viewModel().state.test {
            val state = expectMostRecentItem()
            assertThat(state.progress.adhkar.map { it.id }).isEqualTo(listOf(1, 2))
            assertThat(state.progress.doneCount).isEqualTo(1)
            assertThat(state.progress.started).isTrue()
        }
    }

    @Test
    fun `start over clears the session`() = runTest(main.dispatcher) {
        progress.set(Session.EVENING, mapOf(1 to 1))
        val vm = viewModel()
        vm.state.test {
            vm.onAction(SessionAction.OnStartOverConfirmed)
            assertThat(expectMostRecentItem().progress.started).isFalse()
        }
    }
}
