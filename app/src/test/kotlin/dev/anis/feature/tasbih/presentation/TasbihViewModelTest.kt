package dev.anis.feature.tasbih.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import dev.anis.core.domain.CountResult
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.feature.tasbih.presentation.counter.TasbihAction
import dev.anis.feature.tasbih.presentation.counter.TasbihEvent
import dev.anis.feature.tasbih.presentation.counter.TasbihViewModel
import dev.anis.testing.FakeSettingsRepository
import dev.anis.testing.FakeTasbihRepository
import dev.anis.testing.MainDispatcherExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class TasbihViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    @Test
    fun `end of a round gives the strong pulse`() = runTest(main.dispatcher) {
        val repo = FakeTasbihRepository(TasbihState(phraseId = 0, counts = mapOf(0 to 32)))
        val vm = TasbihViewModel(repo, FakeSettingsRepository())
        vm.events.test {
            vm.onAction(TasbihAction.OnCount)
            assertThat(awaitItem()).isEqualTo(TasbihEvent.Counted(CountResult.TARGET_REACHED))
            vm.onAction(TasbihAction.OnCount)
            assertThat(awaitItem()).isEqualTo(TasbihEvent.Counted(CountResult.COUNTED))
        }
        assertThat(vm.state.value.count).isEqualTo(34)
        assertThat(vm.state.value.total).isEqualTo(2)
    }

    @Test
    fun `undo stops at zero and reset keeps the total`() = runTest(main.dispatcher) {
        val repo = FakeTasbihRepository(TasbihState(phraseId = 1, counts = mapOf(1 to 1), total = 10))
        val vm = TasbihViewModel(repo, FakeSettingsRepository())
        vm.onAction(TasbihAction.OnUndo)
        vm.onAction(TasbihAction.OnUndo)
        assertThat(vm.state.value.count).isEqualTo(0)
        assertThat(vm.state.value.total).isEqualTo(9)
        vm.onAction(TasbihAction.OnCount)
        vm.onAction(TasbihAction.OnResetConfirmed)
        assertThat(vm.state.value.count).isEqualTo(0)
        assertThat(vm.state.value.total).isEqualTo(10)
    }
}
