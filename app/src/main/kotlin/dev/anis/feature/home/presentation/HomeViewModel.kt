package dev.anis.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.tasbih.domain.TasbihRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    observeSessionProgress: ObserveSessionProgress,
    tasbihRepository: TasbihRepository,
) : ViewModel() {

    val state: StateFlow<HomeState> = combine(
        observeSessionProgress(Session.MORNING),
        observeSessionProgress(Session.EVENING),
        tasbihRepository.state,
    ) { morning, evening, tasbih ->
        HomeState(sessions = listOf(morning, evening), tasbih = tasbih)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())
}
