package dev.anis.feature.adhkar.presentation.session

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.SessionProgress
import dev.anis.feature.adhkar.domain.SessionProgressRepository
import dev.anis.feature.adhkar.presentation.session
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(
    savedStateHandle: SavedStateHandle,
    observeSessionProgress: ObserveSessionProgress,
    private val progressRepository: SessionProgressRepository,
) : ViewModel() {

    private val session = savedStateHandle.session()

    val state: StateFlow<SessionState> = observeSessionProgress(session)
        .map(::SessionState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionState(SessionProgress(session)))

    fun onAction(action: SessionAction) {
        when (action) {
            SessionAction.OnStartOverConfirmed -> viewModelScope.launch { progressRepository.reset(session) }
            is SessionAction.OnDhikrClick, SessionAction.OnContinueClick -> Unit
        }
    }
}
