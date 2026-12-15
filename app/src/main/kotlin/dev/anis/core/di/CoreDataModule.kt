package dev.anis.core.di

import dev.anis.core.data.DataStoreSettingsRepository
import dev.anis.core.data.MotionPinchSensor
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.core.data.anisDataStore
import dev.anis.core.domain.LanguageRepository
import dev.anis.core.domain.PinchSensor
import dev.anis.core.domain.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    single { androidContext().anisDataStore }
    singleOf(::DataStoreSettingsRepository) { bind<SettingsRepository>() }
    singleOf(::SystemLanguageRepository) { bind<LanguageRepository>() }
    singleOf(::MotionPinchSensor) { bind<PinchSensor>() }
}
