package dev.anis.feature.adhkar.di

import dev.anis.feature.adhkar.data.AssetAdhkarRepository
import dev.anis.feature.adhkar.data.DataStoreSessionProgressRepository
import dev.anis.feature.adhkar.domain.AdhkarRepository
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.SessionProgressRepository
import dev.anis.feature.adhkar.presentation.counter.DhikrCounterViewModel
import dev.anis.feature.adhkar.presentation.session.SessionViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val adhkarDataModule = module {
    singleOf(::AssetAdhkarRepository) { bind<AdhkarRepository>() }
    // Lambda form: the constructor's clock has a default that Koin should not try to resolve.
    single<SessionProgressRepository> { DataStoreSessionProgressRepository(get()) }
    factoryOf(::ObserveSessionProgress)
}

val adhkarPresentationModule = module {
    viewModelOf(::SessionViewModel)
    viewModelOf(::DhikrCounterViewModel)
}
