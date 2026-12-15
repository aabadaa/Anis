package dev.anis.feature.settings.presentation

sealed interface SettingsAction {
    data class OnHapticsChange(val enabled: Boolean) : SettingsAction
    data class OnAutoAdvanceChange(val enabled: Boolean) : SettingsAction
    data class OnSinglePinchChange(val enabled: Boolean) : SettingsAction
}
