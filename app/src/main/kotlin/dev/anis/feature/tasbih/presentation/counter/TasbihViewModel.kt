package dev.anis.feature.tasbih.presentation.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.CountResult
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import dev.anis.feature.tasbih.domain.TasbihRepository
import dev.anis.feature.tasbih.domain.TasbihState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The free tasbih counter for the selected dhikr. The screen state is the domain [TasbihState] itself. */
class TasbihViewModel(
    private val tasbihRepository: TasbihRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<TasbihState> =
        tasbihRepository.state.stateIn(viewModelScope, SharingStarted.Eagerly, TasbihState())

    private val settings: StateFlow<Settings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    private val eventChannel = Channel<TasbihEvent>(Channel.BUFFERED)
    val events: Flow<TasbihEvent> = eventChannel.receiveAsFlow()

    /** The newest count of the selected dhikr (phrase id to count), written but not yet emitted. */
    private var pending: Pair<Int, Int>? = null

    fun onAction(action: TasbihAction) {
        when (action) {
            TasbihAction.OnCount -> count()
            TasbihAction.OnUndo -> undo()
            TasbihAction.OnResetConfirmed -> {
                pending = null
                viewModelScope.launch { tasbihRepository.reset() }
            }
            TasbihAction.OnPhraseClick, TasbihAction.OnBuzzClick -> Unit
        }
    }

    private fun currentCount(): Int {
        val current = state.value
        return pending?.takeIf { it.first == current.phraseId }?.second ?: current.count
    }

    private fun change(change: Int): Int {
        val next = (currentCount() + change).coerceAtLeast(0)
        val entry = state.value.phraseId to next
        pending = entry
        viewModelScope.launch {
            tasbihRepository.change(change)
            if (pending == entry) pending = null
        }
        return next
    }

    /** TARGET_REACHED at the end of each round, for the stronger buzz. */
    private fun count() {
        val target = state.value.target
        val next = change(+1)
        val result = if (target > 0 && next % target == 0) CountResult.TARGET_REACHED else CountResult.COUNTED
        if (settings.value.haptics) eventChannel.trySend(TasbihEvent.Counted(result))
    }

    private fun undo() {
        if (currentCount() == 0) return
        change(-1)
    }
}
