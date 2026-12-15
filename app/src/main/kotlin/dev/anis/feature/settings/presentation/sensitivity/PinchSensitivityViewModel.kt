package dev.anis.feature.settings.presentation.sensitivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.Sensitivity
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The screen state is the domain [Settings]: the level and whether one pinch counts. */
class PinchSensitivityViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    val state: StateFlow<Settings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())

    fun onAction(action: PinchSensitivityAction) {
        when (action) {
            is PinchSensitivityAction.OnStep -> viewModelScope.launch {
                val level = (state.value.pinchSensitivity + action.delta).coerceIn(Sensitivity.MIN, Sensitivity.MAX)
                settingsRepository.setPinchSensitivity(level)
            }
        }
    }
}
