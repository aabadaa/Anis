package dev.anis.feature.tasbih.presentation.buzz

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

/** Picks how often the selected dhikr buzzes. Saves first, then asks to go back. */
class TasbihBuzzViewModel(private val tasbihRepository: TasbihRepository) : ViewModel() {

    val state: StateFlow<TasbihState> =
        tasbihRepository.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasbihState())

    private val eventChannel = Channel<PickerEvent>(Channel.BUFFERED)
    val events: Flow<PickerEvent> = eventChannel.receiveAsFlow()

    fun onAction(action: TasbihBuzzAction) {
        when (action) {
            is TasbihBuzzAction.OnChoiceClick -> viewModelScope.launch {
                tasbihRepository.setTarget(action.target)
                eventChannel.send(PickerEvent.Done)
            }
        }
    }
}
