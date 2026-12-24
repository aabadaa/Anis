package dev.anis.feature.prayertimes.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.ZoneId

/** The whole city is kept, so the widgets never need the list of cities to work out a time. */
class DataStorePrayerSettingsRepository(private val store: DataStore<Preferences>) : PrayerSettingsRepository {

    override val settings: Flow<PrayerSettings> = store.data.map { prefs ->
        PrayerSettings(
            city = prefs[CITY]?.let(CityDto::decode),
            chosenMethod = prefs[METHOD]?.let { name -> PrayerMethod.entries.firstOrNull { it.name == name } },
            hanafiAsr = prefs[HANAFI_ASR] ?: false,
        )
    }.distinctUntilChanged()

    override suspend fun setCity(city: City) {
        store.edit { it[CITY] = CityDto.encode(city) }
    }

    override suspend fun setMethod(method: PrayerMethod?) {
        store.edit { if (method == null) it.remove(METHOD) else it[METHOD] = method.name }
    }

    override suspend fun setHanafiAsr(hanafi: Boolean) {
        store.edit { it[HANAFI_ASR] = hanafi }
    }

    private companion object {
        val CITY = stringPreferencesKey("prayer_city")
        val METHOD = stringPreferencesKey("prayer_method")
        val HANAFI_ASR = booleanPreferencesKey("prayer_hanafi_asr")
    }
}

@Serializable
internal data class CityDto(
    val name: String,
    val arabicName: String? = null,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val zone: String,
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun encode(city: City): String = json.encodeToString(
            serializer(),
            CityDto(city.name, city.arabicName, city.country, city.latitude, city.longitude, city.zone.id),
        )

        /** Null, so the person is asked again, if the text cannot be read. */
        fun decode(text: String): City? = runCatching {
            val dto = json.decodeFromString(serializer(), text)
            City(dto.name, dto.arabicName, dto.country, dto.latitude, dto.longitude, ZoneId.of(dto.zone))
        }.getOrNull()
    }
}
