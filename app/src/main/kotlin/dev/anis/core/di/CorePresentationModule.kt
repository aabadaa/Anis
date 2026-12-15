package dev.anis.core.di

import dev.anis.core.presentation.OngoingSessionNotifier
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val corePresentationModule = module {
    singleOf(::OngoingSessionNotifier)
}
