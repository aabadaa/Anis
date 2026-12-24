package dev.anis.feature.prayertimes.domain

/** What the person chose on the prayer times setup. There is no city until they pick one. */
data class PrayerSettings(
    val city: City? = null,
    /** Null follows the city's country. */
    val chosenMethod: PrayerMethod? = null,
    /** Asr when a shadow is twice its object (Hanafi) rather than once (the other three schools). */
    val hanafiAsr: Boolean = false,
) {
    val automaticMethod: PrayerMethod
        get() = city?.let { PrayerMethod.forCountry(it.country) } ?: PrayerMethod.MUSLIM_WORLD_LEAGUE

    val method: PrayerMethod get() = chosenMethod ?: automaticMethod
}
