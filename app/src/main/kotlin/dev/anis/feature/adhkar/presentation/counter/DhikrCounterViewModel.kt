package dev.anis.feature.adhkar.presentation.counter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.CountResult
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import dev.anis.feature.adhkar.domain.Dhikr
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.SessionProgress
import dev.anis.feature.adhkar.domain.SessionProgressRepository
import dev.anis.feature.adhkar.presentation.AdhkarNavArgs
import dev.anis.feature.adhkar.presentation.session
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Counts one dhikr at a time. When its target is reached the counter moves to the next unfinished
 * dhikr (or, with auto-advance off, the next count moves on), and finishes when none is left.
 */
class DhikrCounterViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeSessionProgress: ObserveSessionProgress,
    private val progressRepository: SessionProgressRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val session = savedStateHandle.session()

    /** Where the person is in the session. Saved so it survives process death. */
    private var index: Int
        get() = savedStateHandle[KEY_CURRENT] ?: savedStateHandle.get<String>(AdhkarNavArgs.INDEX)?.toIntOrNull() ?: 0
        set(value) {
            savedStateHandle[KEY_CURRENT] = value
        }

    private val settings: StateFlow<Settings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val state: StateFlow<DhikrCounterState> = combine(
        observeSessionProgress(session),
        savedStateHandle.getStateFlow(KEY_CURRENT, index),
        savedStateHandle.getStateFlow(KEY_FINISHED, false),
    ) { progress, current, finished ->
        DhikrCounterState(progress, current.coerceIn(0, (progress.adhkar.size - 1).coerceAtLeast(0)), finished)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DhikrCounterState(SessionProgress(session)))

    private val eventChannel = Channel<DhikrCounterEvent>(Channel.BUFFERED)
    val events: Flow<DhikrCounterEvent> = eventChannel.receiveAsFlow()

    /**
     * Counts written but not yet seen in [state]. Fast pinches or bezel clicks can land before the
     * store emits, so each count starts from the newest value, not the last emitted one.
     */
    private val pending = mutableMapOf<Int, Int>()

    private var advanceJob: Job? = null

    fun onAction(action: DhikrCounterAction) {
        when (action) {
            DhikrCounterAction.OnCount -> count()
            DhikrCounterAction.OnUndo -> undo()
            DhikrCounterAction.OnCloseClick -> Unit
        }
    }

    private fun countOf(progress: SessionProgress, dhikr: Dhikr): Int = pending[dhikr.id] ?: progress.countOf(dhikr)

    private fun count() {
        if (advanceJob?.isActive == true) return
        val current = state.value
        val dhikr = current.dhikr ?: return
        if (current.finished) return

        val before = countOf(current.progress, dhikr)
        val result = when {
            before >= dhikr.count -> CountResult.NO_CHANGE
            before + 1 >= dhikr.count -> CountResult.TARGET_REACHED
            else -> CountResult.COUNTED
        }
        if (result != CountResult.NO_CHANGE) write(dhikr, before + 1, +1)
        vibrate(DhikrCounterEvent.Counted(result))

        when {
            result == CountResult.TARGET_REACHED && settings.value.autoAdvance ->
                advanceJob = viewModelScope.launch {
                    delay(ADVANCE_DELAY_MS)
                    moveOn()
                }
            result == CountResult.NO_CHANGE -> moveOn()
        }
    }

    private fun undo() {
        val current = state.value
        val dhikr = current.dhikr ?: return
        val before = countOf(current.progress, dhikr)
        if (before == 0) return
        write(dhikr, before - 1, -1)
    }

    private fun write(dhikr: Dhikr, newCount: Int, change: Int) {
        pending[dhikr.id] = newCount
        viewModelScope.launch {
            progressRepository.updateCount(session, dhikr.id, dhikr.count, change)
            if (pending[dhikr.id] == newCount) pending.remove(dhikr.id)
        }
    }

    /** Shows the next unfinished dhikr after the current one, wrapping round, or finishes. */
    private fun moveOn() {
        val current = state.value
        val adhkar = current.progress.adhkar
        val order = (current.index + 1..adhkar.lastIndex) + (0 until current.index)
        val next = order.firstOrNull { countOf(current.progress, adhkar[it]) < adhkar[it].count }
        if (next != null) {
            index = next
        } else {
            savedStateHandle[KEY_FINISHED] = true
            vibrate(DhikrCounterEvent.SessionFinished)
        }
    }

    private fun vibrate(event: DhikrCounterEvent) {
        if (settings.value.haptics) eventChannel.trySend(event)
    }

    internal companion object {
        const val ADVANCE_DELAY_MS = 700L
        private const val KEY_CURRENT = "current"
        private const val KEY_FINISHED = "finished"
    }
}
