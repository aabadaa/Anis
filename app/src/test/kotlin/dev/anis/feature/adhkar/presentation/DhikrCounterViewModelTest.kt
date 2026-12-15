package dev.anis.feature.adhkar.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import dev.anis.core.domain.CountResult
import dev.anis.core.domain.Settings
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.counter.DhikrCounterAction
import dev.anis.feature.adhkar.presentation.counter.DhikrCounterEvent
import dev.anis.feature.adhkar.presentation.counter.DhikrCounterViewModel
import dev.anis.testing.FakeAdhkarRepository
import dev.anis.testing.FakeSessionProgressRepository
import dev.anis.testing.FakeSettingsRepository
import dev.anis.testing.MainDispatcherExtension
import dev.anis.testing.dhikr
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class DhikrCounterViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    private val progress = FakeSessionProgressRepository()
    private val adhkar = FakeAdhkarRepository(listOf(dhikr(1, 1), dhikr(2, 3), dhikr(3, 1)))

    private fun viewModel(settings: Settings = Settings(), index: Int = 0) = DhikrCounterViewModel(
        savedStateHandle = SavedStateHandle(
            mapOf(AdhkarNavArgs.SESSION to Session.MORNING.name, AdhkarNavArgs.INDEX to index.toString()),
        ),
        observeSessionProgress = ObserveSessionProgress(adhkar, progress),
        progressRepository = progress,
        settingsRepository = FakeSettingsRepository(settings),
    )

    @Test
    fun `opens at the index from navigation`() = runTest(main.dispatcher) {
        val vm = viewModel(index = 1)
        assertThat(vm.state.value.dhikr?.id).isEqualTo(2)
    }

    @Test
    fun `counting adds one and vibrates`() = runTest(main.dispatcher) {
        val vm = viewModel(index = 1)
        vm.events.test {
            vm.onAction(DhikrCounterAction.OnCount)
            assertThat(awaitItem()).isEqualTo(DhikrCounterEvent.Counted(CountResult.COUNTED))
        }
        assertThat(vm.state.value.count).isEqualTo(1)
    }

    @Test
    fun `fast counts are all kept while the store is slow`() = runTest(main.dispatcher) {
        val vm = viewModel(index = 1)
        progress.holdEmissions = true
        repeat(3) { vm.onAction(DhikrCounterAction.OnCount) }
        assertThat(progress.stored(Session.MORNING)[2]).isEqualTo(3)
    }

    @Test
    fun `reaching the target moves on after the pause and ignores counts meanwhile`() = runTest(main.dispatcher) {
        val vm = viewModel(index = 0)
        vm.onAction(DhikrCounterAction.OnCount)
        vm.onAction(DhikrCounterAction.OnCount)
        assertThat(vm.state.value.index).isEqualTo(0)
        advanceTimeBy(DhikrCounterViewModel.ADVANCE_DELAY_MS + 1)
        assertThat(vm.state.value.index).isEqualTo(1)
        assertThat(vm.state.value.count).isEqualTo(0)
    }

    @Test
    fun `with auto-advance off the next count moves on`() = runTest(main.dispatcher) {
        val vm = viewModel(settings = Settings(autoAdvance = false), index = 0)
        vm.onAction(DhikrCounterAction.OnCount)
        advanceTimeBy(DhikrCounterViewModel.ADVANCE_DELAY_MS + 1)
        assertThat(vm.state.value.index).isEqualTo(0)
        vm.onAction(DhikrCounterAction.OnCount)
        assertThat(vm.state.value.index).isEqualTo(1)
    }

    @Test
    fun `finishing the last open dhikr finishes the session`() = runTest(main.dispatcher) {
        progress.set(Session.MORNING, mapOf(1 to 1, 2 to 3))
        val vm = viewModel(index = 2)
        vm.events.test {
            vm.onAction(DhikrCounterAction.OnCount)
            assertThat(awaitItem()).isEqualTo(DhikrCounterEvent.Counted(CountResult.TARGET_REACHED))
            advanceTimeBy(DhikrCounterViewModel.ADVANCE_DELAY_MS + 1)
            assertThat(awaitItem()).isEqualTo(DhikrCounterEvent.SessionFinished)
        }
        assertThat(vm.state.value.finished).isTrue()
    }

    @Test
    fun `undo never goes below zero`() = runTest(main.dispatcher) {
        val vm = viewModel(index = 1)
        vm.onAction(DhikrCounterAction.OnUndo)
        assertThat(vm.state.value.count).isEqualTo(0)
        vm.onAction(DhikrCounterAction.OnCount)
        vm.onAction(DhikrCounterAction.OnUndo)
        assertThat(vm.state.value.count).isEqualTo(0)
    }

    @Test
    fun `no vibration events while vibration is off`() = runTest(main.dispatcher) {
        val vm = viewModel(settings = Settings(haptics = false), index = 1)
        vm.events.test {
            vm.onAction(DhikrCounterAction.OnCount)
            expectNoEvents()
        }
        assertThat(vm.state.value.finished).isFalse()
    }
}
