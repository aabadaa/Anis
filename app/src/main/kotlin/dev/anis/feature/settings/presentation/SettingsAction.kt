package dev.anis.feature.settings.presentation

import dev.anis.core.domain.AppLanguage

sealed interface SettingsAction {
    data class OnLanguageChange(val language: AppLanguage) : SettingsAction
    data class OnHapticsChange(val enabled: Boolean) : SettingsAction
    data class OnAutoAdvanceChange(val enabled: Boolean) : SettingsAction
    data class OnSinglePinchChange(val enabled: Boolean) : SettingsAction
}
