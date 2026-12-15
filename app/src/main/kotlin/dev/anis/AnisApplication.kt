package dev.anis

import android.app.Application
import dev.anis.core.di.coreDataModule
import dev.anis.core.di.corePresentationModule
import dev.anis.feature.adhkar.di.adhkarDataModule
import dev.anis.feature.adhkar.di.adhkarPresentationModule
import dev.anis.feature.home.di.homePresentationModule
import dev.anis.feature.settings.di.settingsPresentationModule
import dev.anis.feature.tasbih.di.tasbihDataModule
import dev.anis.feature.tasbih.di.tasbihPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AnisApplication : Application() {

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
            )
        }
    }
}
