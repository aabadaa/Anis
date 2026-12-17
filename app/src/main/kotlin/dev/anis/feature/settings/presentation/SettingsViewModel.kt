package dev.anis.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.AppLanguage
import dev.anis.core.domain.LanguageRepository
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The screen state is the domain [Settings] itself. */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val languageRepository: LanguageRepository,
    reminderRepository: ReminderRepository,
) : ViewModel() {

    val state: StateFlow<Settings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())

    /** For the Reminders row's summary. */
    val reminders: StateFlow<ReminderSettings> =
        reminderRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderSettings())

    private val _language = MutableStateFlow(languageRepository.language)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.OnHapticsChange -> viewModelScope.launch { settingsRepository.setHaptics(action.enabled) }
            is SettingsAction.OnAutoAdvanceChange ->
                viewModelScope.launch { settingsRepository.setAutoAdvance(action.enabled) }
            is SettingsAction.OnSinglePinchChange ->
                viewModelScope.launch { settingsRepository.setSinglePinch(action.enabled) }
            is SettingsAction.OnLanguageChange -> {
                languageRepository.setLanguage(action.language)
                _language.value = action.language
            }
        }
    }
}
