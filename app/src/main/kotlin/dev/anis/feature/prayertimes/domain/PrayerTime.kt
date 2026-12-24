package dev.anis.feature.prayertimes.domain

import java.time.Instant
import java.time.LocalDate

/** The six times of a day, in order. Sunrise is no prayer, but it ends the time of fajr. */
enum class PrayerStop { FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA }

/** One [stop] of the city's [date]. Far north, an isha can fall after the midnight that ends its date. */
data class PrayerTime(val stop: PrayerStop, val date: LocalDate, val at: Instant)
