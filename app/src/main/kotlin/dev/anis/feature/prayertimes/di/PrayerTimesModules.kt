package dev.anis.feature.prayertimes.di

import dev.anis.feature.prayertimes.data.AdhanPrayerCalculator
import dev.anis.feature.prayertimes.data.AssetCityRepository
import dev.anis.feature.prayertimes.data.DataStorePrayerSettingsRepository
import dev.anis.feature.prayertimes.data.WatchLocationSource
import dev.anis.feature.prayertimes.domain.CityRepository
import dev.anis.feature.prayertimes.domain.LocationSource
import dev.anis.feature.prayertimes.domain.PrayerCalculator
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerWidgets
import dev.anis.feature.prayertimes.presentation.city.CityPickerViewModel
import dev.anis.feature.prayertimes.presentation.setup.PrayerSetupViewModel
import dev.anis.feature.prayertimes.presentation.times.PrayerTimesViewModel
import dev.anis.feature.prayertimes.widget.SystemPrayerWidgets
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val prayerTimesDataModule = module {
    singleOf(::DataStorePrayerSettingsRepository) { bind<PrayerSettingsRepository>() }
    singleOf(::AssetCityRepository) { bind<CityRepository>() }
    singleOf(::AdhanPrayerCalculator) { bind<PrayerCalculator>() }
    singleOf(::WatchLocationSource) { bind<LocationSource>() }
    singleOf(::PrayerSchedule)
}

val prayerTimesWidgetModule = module {
    singleOf(::SystemPrayerWidgets) { bind<PrayerWidgets>() }
}

val prayerTimesPresentationModule = module {
    // Lambda form: the constructor's clock or time zone has a default that Koin should not try to resolve.
    viewModel { PrayerTimesViewModel(get(), get(), get()) }
    viewModelOf(::PrayerSetupViewModel)
    viewModel { CityPickerViewModel(get(), get(), get(), get(), get()) }
}
