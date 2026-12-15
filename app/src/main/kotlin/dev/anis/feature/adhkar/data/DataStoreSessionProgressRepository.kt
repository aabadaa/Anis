package dev.anis.feature.adhkar.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.anis.core.data.CountsCodec
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.domain.SessionProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Keeps each session's counts with the day they belong to; a stored day other than today reads as empty. */
class DataStoreSessionProgressRepository(
    private val store: DataStore<Preferences>,
    private val today: () -> LocalDate = LocalDate::now,
) : SessionProgressRepository {

    override fun counts(session: Session): Flow<Map<Int, Int>> = store.data.map { prefs ->
        if (prefs[dateKey(session)] == today().toString()) CountsCodec.decode(prefs[countsKey(session)]) else emptyMap()
    }

    override suspend fun updateCount(session: Session, id: Int, target: Int, change: Int): Int {
        var result = 0
        store.edit { prefs ->
            val todayText = today().toString()
            val counts = if (prefs[dateKey(session)] == todayText) {
                CountsCodec.decode(prefs[countsKey(session)]).toMutableMap()
            } else {
                mutableMapOf()
            }
            result = ((counts[id] ?: 0) + change).coerceIn(0, target)
            counts[id] = result
            prefs[dateKey(session)] = todayText
            prefs[countsKey(session)] = CountsCodec.encode(counts)
        }
        return result
    }

    override suspend fun reset(session: Session) {
        store.edit { prefs ->
            prefs.remove(dateKey(session))
            prefs.remove(countsKey(session))
        }
    }

    private fun dateKey(session: Session) = stringPreferencesKey("${session.name.lowercase()}_date")
    private fun countsKey(session: Session) = stringPreferencesKey("${session.name.lowercase()}_counts")
}
