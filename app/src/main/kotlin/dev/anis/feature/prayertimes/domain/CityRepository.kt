package dev.anis.feature.prayertimes.domain

/** The cities bundled with the app. */
interface CityRepository {
    /** Largest first within each country. */
    suspend fun all(): List<City>
}
