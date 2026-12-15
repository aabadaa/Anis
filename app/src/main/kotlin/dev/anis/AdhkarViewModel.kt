package dev.anis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.data.AdhkarRepository
import dev.anis.data.Dhikr
import dev.anis.data.ProgressStore
import dev.anis.data.Session
import dev.anis.data.Settings
import dev.anis.data.TasbihState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One session's adhkar with today's counts. */
data class SessionProgress(
    val session: Session,
    val adhkar: List<Dhikr> = emptyList(),
    val counts: Map<Int, Int> = emptyMap(),
) {
    val loaded: Boolean get() = adhkar.isNotEmpty()

    fun countOf(dhikr: Dhikr): Int = counts[dhikr.id] ?: 0

    fun isDone(dhikr: Dhikr): Boolean = countOf(dhikr) >= dhikr.count

    val doneCount: Int get() = adhkar.count(::isDone)

    val isComplete: Boolean get() = loaded && doneCount == adhkar.size

    /** The first dhikr not yet finished, or 0 when all are done. */
    val firstOpenIndex: Int get() = adhkar.indexOfFirst { !isDone(it) }.coerceAtLeast(0)
}

/** What a count did, so the screen can pick the right vibration. */
enum class CountResult { COUNTED, TARGET_REACHED, NO_CHANGE }

class AdhkarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AdhkarRepository(application)
    private val store = ProgressStore(application)

    private val sessions: Map<Session, StateFlow<SessionProgress>> = Session.entries.associateWith { session ->
        combine(flow { emit(repository.forSession(session)) }, store.counts(session)) { adhkar, counts ->
            SessionProgress(session, adhkar, counts)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionProgress(session))
    }

    fun progress(session: Session): StateFlow<SessionProgress> = sessions.getValue(session)

    val tasbih: StateFlow<TasbihState> =
        store.tasbih.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasbihState())

    val settings: StateFlow<Settings> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    /**
     * Counts written to disk but not yet seen in [progress]. Fast pinches or bezel clicks can land
     * before the store emits, so each count starts from the newest value, not the last emitted one.
     */
    private val pending = mutableMapOf<Pair<Session, Int>, Int>()

    private fun currentCount(session: Session, dhikr: Dhikr): Int =
        pending[session to dhikr.id] ?: progress(session).value.countOf(dhikr)

    private fun write(session: Session, dhikr: Dhikr, newCount: Int, change: Int) {
        val key = session to dhikr.id
        pending[key] = newCount
        viewModelScope.launch {
            store.updateCount(session, dhikr.id, dhikr.count, change)
            if (pending[key] == newCount) pending.remove(key)
        }
    }

    /** Counts one for [dhikr] and says whether that finished it, so the screen can vibrate at once. */
    fun count(session: Session, dhikr: Dhikr): CountResult {
        val current = currentCount(session, dhikr)
        if (current >= dhikr.count) return CountResult.NO_CHANGE
        write(session, dhikr, current + 1, +1)
        return if (current + 1 >= dhikr.count) CountResult.TARGET_REACHED else CountResult.COUNTED
    }

    fun undo(session: Session, dhikr: Dhikr) {
        val current = currentCount(session, dhikr)
        if (current == 0) return
        write(session, dhikr, current - 1, -1)
    }

    fun resetSession(session: Session) {
        pending.keys.removeAll { it.first == session }
        viewModelScope.launch { store.resetSession(session) }
    }

    /** The newest count of the selected tasbih dhikr, written but not yet emitted. */
    private var pendingTasbih: Pair<Int, Int>? = null

    private fun tasbihCount(): Int {
        val state = tasbih.value
        return pendingTasbih?.takeIf { it.first == state.phraseId }?.second ?: state.count
    }

    private fun changeTasbih(change: Int): Int {
        val phraseId = tasbih.value.phraseId
        val next = (tasbihCount() + change).coerceAtLeast(0)
        val entry = phraseId to next
        pendingTasbih = entry
        viewModelScope.launch {
            store.changeTasbih(change)
            if (pendingTasbih == entry) pendingTasbih = null
        }
        return next
    }

    /** Counts one for the selected dhikr. TARGET_REACHED at the end of each round, for the stronger buzz. */
    fun countTasbih(): CountResult {
        val target = tasbih.value.target
        val next = changeTasbih(+1)
        return if (target > 0 && next % target == 0) CountResult.TARGET_REACHED else CountResult.COUNTED
    }

    fun undoTasbih() {
        if (tasbihCount() == 0) return
        changeTasbih(-1)
    }

    fun resetTasbih() {
        pendingTasbih = null
        viewModelScope.launch { store.resetTasbih() }
    }

    fun selectTasbihPhrase(id: Int) {
        pendingTasbih = null
        viewModelScope.launch { store.selectTasbihPhrase(id) }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch { store.setTasbihTarget(target) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { store.setHaptics(enabled) }
    }

    fun setAutoAdvance(enabled: Boolean) {
        viewModelScope.launch { store.setAutoAdvance(enabled) }
    }
}
