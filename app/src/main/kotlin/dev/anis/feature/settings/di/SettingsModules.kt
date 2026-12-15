package dev.anis.feature.settings.di

import dev.anis.feature.settings.presentation.SettingsViewModel
import dev.anis.feature.settings.presentation.sensitivity.PinchSensitivityViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsPresentationModule = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::PinchSensitivityViewModel)
}
