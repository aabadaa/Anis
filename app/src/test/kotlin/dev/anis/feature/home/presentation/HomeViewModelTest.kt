package dev.anis.feature.home.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.Period
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.testing.FakeAdhkarRepository
import dev.anis.testing.FakeSessionProgressRepository
import dev.anis.testing.FakeTasbihRepository
import dev.anis.testing.MainDispatcherExtension
import dev.anis.testing.dhikr
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class HomeViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    @Test
    fun `shows both sessions' progress and the tasbih`() = runTest(main.dispatcher) {
        val progress = FakeSessionProgressRepository()
        progress.set(Session.MORNING, mapOf(1 to 1))
        val adhkar = FakeAdhkarRepository(listOf(dhikr(1, 1), dhikr(2, 1, Period.EVENING)))
        val vm = HomeViewModel(
            ObserveSessionProgress(adhkar, progress),
            FakeTasbihRepository(TasbihState(phraseId = 2, counts = mapOf(2 to 12))),
        )
        vm.state.test {
            val state = expectMostRecentItem()
            assertThat(state.sessions.map { it.session to it.doneCount })
                .isEqualTo(listOf(Session.MORNING to 1, Session.EVENING to 0))
            assertThat(state.tasbih.count).isEqualTo(12)
        }
    }
}
