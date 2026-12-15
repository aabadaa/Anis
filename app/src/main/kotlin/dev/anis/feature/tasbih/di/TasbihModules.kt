package dev.anis.feature.tasbih.di

import dev.anis.feature.tasbih.data.DataStoreTasbihRepository
import dev.anis.feature.tasbih.domain.TasbihRepository
import dev.anis.feature.tasbih.presentation.buzz.TasbihBuzzViewModel
import dev.anis.feature.tasbih.presentation.counter.TasbihViewModel
import dev.anis.feature.tasbih.presentation.phrase.TasbihPhraseViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tasbihDataModule = module {
    singleOf(::DataStoreTasbihRepository) { bind<TasbihRepository>() }
}

val tasbihPresentationModule = module {
    viewModelOf(::TasbihViewModel)
    viewModelOf(::TasbihPhraseViewModel)
    viewModelOf(::TasbihBuzzViewModel)
}
