package dev.anis.feature.prayertimes.domain

/** How the times are calculated: the convention an authority uses for fajr and isha. */
enum class PrayerMethod {
    MUSLIM_WORLD_LEAGUE,
    UMM_AL_QURA,
    EGYPTIAN,
    KARACHI,
    DUBAI,
    QATAR,
    KUWAIT,
    SINGAPORE,
    TURKEY,
    NORTH_AMERICA,
    MOONSIGHTING_COMMITTEE,
    ;

    companion object {
        /**
         * The method commonly used in a [country]. Iran follows the Tehran method, which the
         * calculation library does not have, so it gets the Muslim World League like the rest.
         */
        fun forCountry(country: String): PrayerMethod = when (country) {
            "SA" -> UMM_AL_QURA
            "AE" -> DUBAI
            "QA" -> QATAR
            "KW" -> KUWAIT
            "EG", "SD", "LY", "SO" -> EGYPTIAN
            "PK", "IN", "BD", "AF", "LK" -> KARACHI
            "SG", "MY", "ID", "BN" -> SINGAPORE
            "TR" -> TURKEY
            "US", "CA" -> NORTH_AMERICA
            else -> MUSLIM_WORLD_LEAGUE
        }
    }
}
