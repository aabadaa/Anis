package dev.anis.feature.prayertimes.domain

import kotlinx.coroutines.flow.Flow

interface PrayerSettingsRepository {
    val settings: Flow<PrayerSettings>

    suspend fun setCity(city: City)

    /** Null goes back to the method of the city's country. */
    suspend fun setMethod(method: PrayerMethod?)

    suspend fun setHanafiAsr(hanafi: Boolean)
}
