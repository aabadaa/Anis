package dev.anis.feature.tasbih.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.anis.core.data.CountsCodec
import dev.anis.feature.tasbih.domain.TasbihPhrases
import dev.anis.feature.tasbih.domain.TasbihRepository
import dev.anis.feature.tasbih.domain.TasbihState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreTasbihRepository(private val store: DataStore<Preferences>) : TasbihRepository {

    override val state: Flow<TasbihState> = store.data.map(::read)

    private fun read(prefs: Preferences) = TasbihState(
        phraseId = prefs[PHRASE] ?: 0,
        counts = CountsCodec.decode(prefs[COUNTS]),
        targets = CountsCodec.decode(prefs[TARGETS]),
        total = prefs[TOTAL] ?: 0,
    )

    override suspend fun change(change: Int) {
        store.edit { prefs ->
            val current = read(prefs)
            if (change < 0 && current.count == 0) return@edit
            prefs[COUNTS] = CountsCodec.encode(current.counts + (current.phraseId to (current.count + change).coerceAtLeast(0)))
            prefs[TOTAL] = (current.total + change).coerceAtLeast(0)
        }
    }

    override suspend fun reset() {
        store.edit { prefs ->
            val current = read(prefs)
            prefs[COUNTS] = CountsCodec.encode(current.counts - current.phraseId)
        }
    }

    override suspend fun selectPhrase(id: Int) {
        store.edit { it[PHRASE] = TasbihPhrases.byId(id).id }
    }

    override suspend fun setTarget(target: Int) {
        store.edit { prefs ->
            val current = read(prefs)
            prefs[TARGETS] = CountsCodec.encode(current.targets + (current.phraseId to target), keepZero = true)
        }
    }

    private companion object {
        val PHRASE = intPreferencesKey("tasbih_phrase")
        val COUNTS = stringPreferencesKey("tasbih_counts")
        val TARGETS = stringPreferencesKey("tasbih_targets")
        val TOTAL = intPreferencesKey("tasbih_total")
    }
}
