package dev.anis.feature.home.presentation

import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.domain.SessionProgress
import dev.anis.feature.tasbih.domain.TasbihState

data class HomeState(
    val sessions: List<SessionProgress> = Session.entries.map(::SessionProgress),
    val tasbih: TasbihState = TasbihState(),
)
