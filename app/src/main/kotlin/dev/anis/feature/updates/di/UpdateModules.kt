package dev.anis.feature.updates.di

import dev.anis.feature.updates.data.GitHubReleases
import dev.anis.feature.updates.data.GitHubUpdateRepository
import dev.anis.feature.updates.data.PackageUpdateInstaller
import dev.anis.feature.updates.data.UpdateNotifier
import dev.anis.feature.updates.domain.UpdateInstaller
import dev.anis.feature.updates.domain.UpdateRepository
import dev.anis.feature.updates.presentation.UpdateViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val updatesDataModule = module {
    singleOf(::GitHubReleases)
    singleOf(::GitHubUpdateRepository) { bind<UpdateRepository>() }
    singleOf(::PackageUpdateInstaller) { bind<UpdateInstaller>() }
    singleOf(::UpdateNotifier)
}

val updatesPresentationModule = module {
    viewModelOf(::UpdateViewModel)
}
