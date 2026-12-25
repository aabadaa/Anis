package dev.anis.feature.updates.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.UpdateInstaller
import dev.anis.feature.updates.domain.UpdateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Checks as soon as the screen opens. */
class UpdateViewModel(
    private val repository: UpdateRepository,
    private val installer: UpdateInstaller,
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateState(repository.installed))
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private var release: AppRelease? = null

    init {
        viewModelScope.launch {
            installer.failures.collect { release?.let { show(UpdateStep.InstallFailed(it.version)) } }
        }
        check()
    }

    fun onAction(action: UpdateAction) {
        when (action) {
            UpdateAction.OnCheck -> check()
            UpdateAction.OnInstall -> install(askFirst = true)
            UpdateAction.OnNoPermissionScreen -> install(askFirst = false)
            UpdateAction.OnResume -> {
                val waiting = _state.value.step as? UpdateStep.NeedsPermission
                if (waiting != null && installer.isAllowed()) show(UpdateStep.Available(waiting.version))
            }
        }
    }

    private fun check() {
        show(UpdateStep.Checking)
        viewModelScope.launch {
            val step = try {
                release = repository.check()
                release?.let { UpdateStep.Available(it.version) } ?: UpdateStep.UpToDate
            } catch (_: IOException) {
                UpdateStep.CheckFailed
            }
            show(step)
            release?.let { found ->
                val notes = repository.whatsNew(found)
                _state.update { it.copy(whatsNew = notes) }
            }
        }
    }

    private fun install(askFirst: Boolean) {
        val release = release ?: return
        val step = _state.value.step
        if (step is UpdateStep.Downloading || step == UpdateStep.Installing) return
        if (askFirst && !installer.isAllowed()) {
            show(UpdateStep.NeedsPermission(release.version))
            return
        }
        show(UpdateStep.Downloading(release.version, 0f))
        viewModelScope.launch {
            try {
                installer.install(release) { progress ->
                    show(if (progress < 1f) UpdateStep.Downloading(release.version, progress) else UpdateStep.Installing)
                }
            } catch (_: IOException) {
                show(UpdateStep.InstallFailed(release.version))
            }
        }
    }

    private fun show(step: UpdateStep) = _state.update { it.copy(step = step) }
}
