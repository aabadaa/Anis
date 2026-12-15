package dev.anis.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreSettingsRepository(private val store: DataStore<Preferences>) : SettingsRepository {

    override val settings: Flow<Settings> = store.data.map { prefs ->
        Settings(
            haptics = prefs[HAPTICS] ?: true,
            autoAdvance = prefs[AUTO_ADVANCE] ?: true,
        )
    }

    override suspend fun setHaptics(enabled: Boolean) {
        store.edit { it[HAPTICS] = enabled }
    }

    override suspend fun setAutoAdvance(enabled: Boolean) {
        store.edit { it[AUTO_ADVANCE] = enabled }
    }

    private companion object {
        val HAPTICS = booleanPreferencesKey("haptics")
        val AUTO_ADVANCE = booleanPreferencesKey("auto_advance")
    }
}
