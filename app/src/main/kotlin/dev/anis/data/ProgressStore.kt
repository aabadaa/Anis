package dev.anis.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "adhkar_progress")

data class Settings(
    val haptics: Boolean = true,
    val autoAdvance: Boolean = true,
)

/**
 * The free tasbih. Each dhikr keeps its own count and its own buzz interval;
 * [count] and [target] are those of the selected [phraseId].
 */
data class TasbihState(
    val phraseId: Int = 0,
    val counts: Map<Int, Int> = emptyMap(),
    val targets: Map<Int, Int> = emptyMap(),
    val total: Int = 0,
) {
    val phrase: TasbihPhrase get() = tasbihPhrase(phraseId)
    val count: Int get() = countOf(phraseId)
    val target: Int get() = targetOf(phraseId)

    fun countOf(id: Int): Int = counts[id] ?: 0

    /** The buzz interval chosen for dhikr [id], or its default. 0 means no round buzz. */
    fun targetOf(id: Int): Int = targets[id] ?: tasbihPhrase(id).defaultTarget
}

/**
 * Keeps today's counts for each session, the free tasbih counter and the settings.
 * A session's counts start again from zero on a new calendar day.
 */
class ProgressStore(context: Context, private val today: () -> LocalDate = LocalDate::now) {

    private val store = context.applicationContext.dataStore

    fun counts(session: Session): Flow<Map<Int, Int>> = store.data.map { prefs ->
        if (prefs[dateKey(session)] == today().toString()) decode(prefs[countsKey(session)]) else emptyMap()
    }

    /** Applies [change] to the stored count of dhikr [id], keeping it within 0..[target]. */
    suspend fun updateCount(session: Session, id: Int, target: Int, change: Int): Int {
        var result = 0
        store.edit { prefs ->
            val todayText = today().toString()
            val counts = if (prefs[dateKey(session)] == todayText) {
                decode(prefs[countsKey(session)]).toMutableMap()
            } else {
                mutableMapOf()
            }
            result = ((counts[id] ?: 0) + change).coerceIn(0, target)
            counts[id] = result
            prefs[dateKey(session)] = todayText
            prefs[countsKey(session)] = encode(counts)
        }
        return result
    }

    suspend fun resetSession(session: Session) {
        store.edit { prefs ->
            prefs.remove(dateKey(session))
            prefs.remove(countsKey(session))
        }
    }

    val tasbih: Flow<TasbihState> = store.data.map(::tasbihState)

    private fun tasbihState(prefs: Preferences) = TasbihState(
        phraseId = prefs[TASBIH_PHRASE] ?: 0,
        counts = decode(prefs[TASBIH_COUNTS]),
        targets = decode(prefs[TASBIH_TARGETS]),
        total = prefs[TASBIH_TOTAL] ?: 0,
    )

    /** Adds [change] (1 or -1) to the selected dhikr's count and returns the new state. */
    suspend fun changeTasbih(change: Int): TasbihState {
        var state = TasbihState()
        store.edit { prefs ->
            val current = tasbihState(prefs)
            if (change < 0 && current.count == 0) {
                state = current
                return@edit
            }
            val counts = current.counts.toMutableMap()
            counts[current.phraseId] = (current.count + change).coerceAtLeast(0)
            prefs[TASBIH_COUNTS] = encode(counts)
            prefs[TASBIH_TOTAL] = (current.total + change).coerceAtLeast(0)
            state = tasbihState(prefs)
        }
        return state
    }

    /** Sets the selected dhikr's count back to zero. The running total stays. */
    suspend fun resetTasbih() {
        store.edit { prefs ->
            val current = tasbihState(prefs)
            prefs[TASBIH_COUNTS] = encode(current.counts - current.phraseId)
        }
    }

    suspend fun selectTasbihPhrase(id: Int) {
        store.edit { it[TASBIH_PHRASE] = tasbihPhrase(id).id }
    }

    /** Sets how often the selected dhikr buzzes. 0 turns the round buzz off. */
    suspend fun setTasbihTarget(target: Int) {
        store.edit { prefs ->
            val current = tasbihState(prefs)
            prefs[TASBIH_TARGETS] = encode(current.targets + (current.phraseId to target), keepZero = true)
        }
    }

    val settings: Flow<Settings> = store.data.map { prefs ->
        Settings(
            haptics = prefs[HAPTICS] ?: true,
            autoAdvance = prefs[AUTO_ADVANCE] ?: true,
        )
    }

    suspend fun setHaptics(enabled: Boolean) {
        store.edit { it[HAPTICS] = enabled }
    }

    suspend fun setAutoAdvance(enabled: Boolean) {
        store.edit { it[AUTO_ADVANCE] = enabled }
    }

    private fun dateKey(session: Session) = stringPreferencesKey("${session.name.lowercase()}_date")
    private fun countsKey(session: Session) = stringPreferencesKey("${session.name.lowercase()}_counts")

    private companion object {
        val TASBIH_PHRASE = intPreferencesKey("tasbih_phrase")
        val TASBIH_COUNTS = stringPreferencesKey("tasbih_counts")
        val TASBIH_TARGETS = stringPreferencesKey("tasbih_targets")
        val TASBIH_TOTAL = intPreferencesKey("tasbih_total")
        val HAPTICS = booleanPreferencesKey("haptics")
        val AUTO_ADVANCE = booleanPreferencesKey("auto_advance")

        /** "id:count,id:count" */
        fun decode(text: String?): Map<Int, Int> =
            text.orEmpty().split(',').mapNotNull { entry ->
                val parts = entry.split(':')
                val id = parts.getOrNull(0)?.toIntOrNull()
                val count = parts.getOrNull(1)?.toIntOrNull()
                if (id != null && count != null) id to count else null
            }.toMap()

        fun encode(counts: Map<Int, Int>, keepZero: Boolean = false): String =
            counts.entries.filter { keepZero || it.value > 0 }.joinToString(",") { "${it.key}:${it.value}" }
    }
}
