package dev.anis.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import dev.anis.core.domain.Sensitivity
import dev.anis.core.domain.Settings
import dev.anis.core.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreSettingsRepository(private val store: DataStore<Preferences>) : SettingsRepository {

    override val settings: Flow<Settings> = store.data.map { prefs ->
        Settings(
            haptics = prefs[HAPTICS] ?: true,
            autoAdvance = prefs[AUTO_ADVANCE] ?: true,
            singlePinch = prefs[SINGLE_PINCH] ?: false,
            pinchSensitivity = prefs[PINCH_SENSITIVITY] ?: Sensitivity.DEFAULT,
        )
    }

    override suspend fun setHaptics(enabled: Boolean) {
        store.edit { it[HAPTICS] = enabled }
    }

    override suspend fun setAutoAdvance(enabled: Boolean) {
        store.edit { it[AUTO_ADVANCE] = enabled }
    }

    override suspend fun setSinglePinch(enabled: Boolean) {
        store.edit { it[SINGLE_PINCH] = enabled }
    }

    override suspend fun setPinchSensitivity(level: Int) {
        store.edit { it[PINCH_SENSITIVITY] = level.coerceIn(Sensitivity.MIN, Sensitivity.MAX) }
    }

    private companion object {
        val HAPTICS = booleanPreferencesKey("haptics")
        val AUTO_ADVANCE = booleanPreferencesKey("auto_advance")
        val SINGLE_PINCH = booleanPreferencesKey("single_pinch")
        val PINCH_SENSITIVITY = intPreferencesKey("pinch_sensitivity")
    }
}
