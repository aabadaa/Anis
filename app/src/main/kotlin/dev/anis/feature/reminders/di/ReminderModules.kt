package dev.anis.feature.reminders.di

import dev.anis.feature.reminders.data.AlarmReminderScheduler
import dev.anis.feature.reminders.data.DataStoreReminderRepository
import dev.anis.feature.reminders.data.ReminderNotifier
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.presentation.RemindersViewModel
import dev.anis.feature.reminders.presentation.count.RandomCountViewModel
import dev.anis.feature.reminders.presentation.time.ReminderTimeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val remindersDataModule = module {
    singleOf(::DataStoreReminderRepository) { bind<ReminderRepository>() }
    // Lambda form: the constructor's clock has a default that Koin should not try to resolve.
    single<ReminderScheduler> { AlarmReminderScheduler(androidContext()) }
    singleOf(::ReminderNotifier)
}

val remindersPresentationModule = module {
    viewModelOf(::RemindersViewModel)
    viewModelOf(::ReminderTimeViewModel)
    viewModelOf(::RandomCountViewModel)
}
