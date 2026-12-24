package dev.anis.feature.prayertimes.domain

/** Asks the watch where it is, once. */
fun interface LocationSource {
    suspend fun locate(): LocationResult
}

sealed interface LocationResult {
    data class Found(val latitude: Double, val longitude: Double) : LocationResult

    /** Location is off in the watch's settings. */
    data object TurnedOff : LocationResult

    /** Location is on, but no position came in time. */
    data object NotFound : LocationResult
}
