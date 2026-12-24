package dev.anis.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.AppLanguage
import dev.anis.core.domain.LanguageRepository
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerWidgets
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.UpdateRepository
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
    prayerRepository: PrayerSettingsRepository,
    private val prayerWidgets: PrayerWidgets,
    updateRepository: UpdateRepository,
) : ViewModel() {

    val state: StateFlow<Settings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())

    /** For the Reminders row's summary. */
    val reminders: StateFlow<ReminderSettings> =
        reminderRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderSettings())

    /** For the prayer times rows: the city and the method. */
    val prayers: StateFlow<PrayerSettings> =
        prayerRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrayerSettings())

    /** For the Updates row: the installed version, and a newer one if the last check found it. */
    val installed: AppVersion = updateRepository.installed
    val newer: StateFlow<AppVersion?> =
        updateRepository.newer.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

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
                // The widgets are drawn in the app's language.
                viewModelScope.launch { prayerWidgets.refresh() }
            }
        }
    }
}
