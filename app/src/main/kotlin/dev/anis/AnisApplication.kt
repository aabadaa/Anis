package dev.anis

import android.app.Application
import android.content.Context
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.core.di.coreDataModule
import dev.anis.core.di.corePresentationModule
import dev.anis.feature.adhkar.di.adhkarDataModule
import dev.anis.feature.adhkar.di.adhkarPresentationModule
import dev.anis.feature.home.di.homePresentationModule
import dev.anis.feature.prayertimes.di.prayerTimesDataModule
import dev.anis.feature.prayertimes.di.prayerTimesPresentationModule
import dev.anis.feature.prayertimes.di.prayerTimesWidgetModule
import dev.anis.feature.reminders.di.remindersDataModule
import dev.anis.feature.reminders.di.remindersPresentationModule
import dev.anis.feature.settings.di.settingsPresentationModule
import dev.anis.feature.tasbih.di.tasbihDataModule
import dev.anis.feature.tasbih.di.tasbihPresentationModule
import dev.anis.feature.updates.data.UpdateCheckWorker
import dev.anis.feature.updates.di.updatesDataModule
import dev.anis.feature.updates.di.updatesPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AnisApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(SystemLanguageRepository.localized(base))
    }

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AnisApplication)
            modules(
                // core
                coreDataModule,
                corePresentationModule,
                // features
                adhkarDataModule,
                adhkarPresentationModule,
                tasbihDataModule,
                tasbihPresentationModule,
                homePresentationModule,
                settingsPresentationModule,
                remindersDataModule,
                remindersPresentationModule,
                prayerTimesDataModule,
                prayerTimesWidgetModule,
                prayerTimesPresentationModule,
                updatesDataModule,
                updatesPresentationModule,
            )
        }
        UpdateCheckWorker.schedule(this)
    }
}
