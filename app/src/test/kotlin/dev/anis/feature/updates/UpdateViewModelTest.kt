package dev.anis.feature.updates

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.UpdateInstaller
import dev.anis.feature.updates.domain.VersionNotes
import dev.anis.feature.updates.presentation.UpdateAction
import dev.anis.feature.updates.presentation.UpdateStep
import dev.anis.feature.updates.presentation.UpdateViewModel
import dev.anis.testing.FakeUpdateRepository
import dev.anis.testing.MainDispatcherExtension
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import java.io.IOException

class UpdateViewModelTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    private val next = AppVersion("0.4.0")
    private val release = AppRelease(next, "https://example.org/a.apk", 7, null)
    private val repository = FakeUpdateRepository(release)
    private val installer = FakeInstaller()

    private fun viewModel() = UpdateViewModel(repository, installer)
    private val UpdateViewModel.step get() = state.value.step

    @Test
    fun `finds a new version when the screen opens`() {
        assertThat(viewModel().step).isEqualTo(UpdateStep.Available(next))
    }

    @Test
    fun `shows what is new when it finds a new version`() {
        repository.notes = listOf(VersionNotes(next, listOf("Updates from the watch")))
        assertThat(viewModel().state.value.whatsNew).isEqualTo(repository.notes)
    }

    @Test
    fun `says so when there is none, or when it cannot ask`() {
        repository.release = null
        val vm = viewModel()
        assertThat(vm.step).isEqualTo(UpdateStep.UpToDate)

        repository.offline = true
        vm.onAction(UpdateAction.OnCheck)
        assertThat(vm.step).isEqualTo(UpdateStep.CheckFailed)
    }

    @Test
    fun `asks for permission before downloading`() {
        installer.allowed = false
        val vm = viewModel()
        vm.onAction(UpdateAction.OnInstall)
        assertThat(vm.step).isEqualTo(UpdateStep.NeedsPermission(next))
        assertThat(installer.installed).isEmpty()

        installer.allowed = true
        vm.onAction(UpdateAction.OnResume)
        vm.onAction(UpdateAction.OnInstall)
        assertThat(vm.step).isEqualTo(UpdateStep.Installing)
        assertThat(installer.installed).isEqualTo(listOf(release))
    }

    @Test
    fun `installs without the permission screen when the watch has none`() {
        installer.allowed = false
        val vm = viewModel()
        vm.onAction(UpdateAction.OnInstall)
        vm.onAction(UpdateAction.OnNoPermissionScreen)
        assertThat(installer.installed).isEqualTo(listOf(release))
    }

    @Test
    fun `can try again after a broken download or a refusal by the system`() {
        installer.broken = true
        val vm = viewModel()
        vm.onAction(UpdateAction.OnInstall)
        assertThat(vm.step).isEqualTo(UpdateStep.InstallFailed(next))

        installer.broken = false
        vm.onAction(UpdateAction.OnInstall)
        assertThat(vm.step).isEqualTo(UpdateStep.Installing)

        installer.failures.tryEmit(Unit)
        assertThat(vm.step).isEqualTo(UpdateStep.InstallFailed(next))
    }

    private class FakeInstaller : UpdateInstaller {
        var allowed = true
        var broken = false
        val installed = mutableListOf<AppRelease>()
        override val failures = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        override fun isAllowed() = allowed
        override suspend fun install(release: AppRelease, onProgress: (Float) -> Unit) {
            if (broken) throw IOException()
            onProgress(1f)
            installed += release
        }
    }
}
