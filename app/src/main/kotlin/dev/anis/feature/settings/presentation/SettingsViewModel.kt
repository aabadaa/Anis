package dev.anis.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The screen state is the domain [Settings] itself. */
class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    val state: StateFlow<Settings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())

    fun onAction(action: SettingsAction) {
        viewModelScope.launch {
            when (action) {
                is SettingsAction.OnHapticsChange -> settingsRepository.setHaptics(action.enabled)
                is SettingsAction.OnAutoAdvanceChange -> settingsRepository.setAutoAdvance(action.enabled)
                is SettingsAction.OnSinglePinchChange -> settingsRepository.setSinglePinch(action.enabled)
            }
        }
    }
}
