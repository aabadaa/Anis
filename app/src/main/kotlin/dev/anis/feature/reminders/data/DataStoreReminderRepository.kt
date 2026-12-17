package dev.anis.feature.reminders.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime

/** Times are kept as minutes after midnight. */
class DataStoreReminderRepository(private val store: DataStore<Preferences>) : ReminderRepository {

    override val settings: Flow<ReminderSettings> = store.data.map(::read)

    override suspend fun update(change: (ReminderSettings) -> ReminderSettings): ReminderSettings {
        var result = ReminderSettings()
        store.edit { prefs ->
            result = change(read(prefs))
            write(prefs, result)
        }
        return result
    }

    private fun read(prefs: Preferences): ReminderSettings {
        val defaults = ReminderSettings()
        return ReminderSettings(
            morning = prefs[MORNING] ?: defaults.morning,
            morningTime = prefs[MORNING_TIME]?.toTime() ?: defaults.morningTime,
            evening = prefs[EVENING] ?: defaults.evening,
            eveningTime = prefs[EVENING_TIME]?.toTime() ?: defaults.eveningTime,
            random = prefs[RANDOM] ?: defaults.random,
            randomPerDay = prefs[RANDOM_PER_DAY] ?: defaults.randomPerDay,
            randomFrom = prefs[RANDOM_FROM]?.toTime() ?: defaults.randomFrom,
            randomTo = prefs[RANDOM_TO]?.toTime() ?: defaults.randomTo,
        )
    }

    private fun write(prefs: MutablePreferences, settings: ReminderSettings) {
        prefs[MORNING] = settings.morning
        prefs[MORNING_TIME] = settings.morningTime.toMinutes()
        prefs[EVENING] = settings.evening
        prefs[EVENING_TIME] = settings.eveningTime.toMinutes()
        prefs[RANDOM] = settings.random
        prefs[RANDOM_PER_DAY] =
            settings.randomPerDay.coerceIn(ReminderSettings.MIN_PER_DAY, ReminderSettings.MAX_PER_DAY)
        prefs[RANDOM_FROM] = settings.randomFrom.toMinutes()
        prefs[RANDOM_TO] = settings.randomTo.toMinutes()
    }

    private fun Int.toTime(): LocalTime = LocalTime.of((this / 60) % 24, this % 60)
    private fun LocalTime.toMinutes(): Int = hour * 60 + minute

    private companion object {
        val MORNING = booleanPreferencesKey("reminder_morning")
        val MORNING_TIME = intPreferencesKey("reminder_morning_time")
        val EVENING = booleanPreferencesKey("reminder_evening")
        val EVENING_TIME = intPreferencesKey("reminder_evening_time")
        val RANDOM = booleanPreferencesKey("reminder_random")
        val RANDOM_PER_DAY = intPreferencesKey("reminder_random_per_day")
        val RANDOM_FROM = intPreferencesKey("reminder_random_from")
        val RANDOM_TO = intPreferencesKey("reminder_random_to")
    }
}
