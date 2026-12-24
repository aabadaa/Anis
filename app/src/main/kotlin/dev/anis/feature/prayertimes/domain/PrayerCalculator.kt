package dev.anis.feature.prayertimes.domain

import java.time.LocalDate

/** Works out the six times of a day from the sun, with no network. */
fun interface PrayerCalculator {
    fun timesOf(date: LocalDate, city: City, method: PrayerMethod, hanafiAsr: Boolean): List<PrayerTime>
}
