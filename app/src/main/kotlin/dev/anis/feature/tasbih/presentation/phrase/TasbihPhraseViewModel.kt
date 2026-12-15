package dev.anis.feature.tasbih.presentation.phrase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.feature.tasbih.domain.TasbihRepository
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.feature.tasbih.presentation.PickerEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Picks the tasbih dhikr. Saves first, then asks to go back, so leaving cannot cancel the write. */
class TasbihPhraseViewModel(private val tasbihRepository: TasbihRepository) : ViewModel() {

    val state: StateFlow<TasbihState> =
        tasbihRepository.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasbihState())

    private val eventChannel = Channel<PickerEvent>(Channel.BUFFERED)
    val events: Flow<PickerEvent> = eventChannel.receiveAsFlow()

    fun onAction(action: TasbihPhraseAction) {
        when (action) {
            is TasbihPhraseAction.OnPhraseClick -> viewModelScope.launch {
                tasbihRepository.selectPhrase(action.id)
                eventChannel.send(PickerEvent.Done)
            }
        }
    }
}
