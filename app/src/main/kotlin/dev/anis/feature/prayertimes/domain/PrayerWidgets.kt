package dev.anis.feature.prayertimes.domain

/** The watch face complications and the tile, which live outside the app. */
fun interface PrayerWidgets {
    /** Asks them to draw again, and sets the alarm for the next time they should. */
    suspend fun refresh()
}
