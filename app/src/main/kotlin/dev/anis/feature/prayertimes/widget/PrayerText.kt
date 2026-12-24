package dev.anis.feature.prayertimes.widget

import android.content.Context
import dev.anis.feature.prayertimes.domain.PrayerMoment
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.domain.PrayerTime
import dev.anis.feature.prayertimes.presentation.nameRes
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm", Locale.US)

/** "12:35": 12-hour, without AM or PM since the prayer's name tells, and always in Western digits. */
fun PrayerTime.clockText(zone: ZoneId): String = CLOCK.format(at.atZone(zone))

/** "3:28", hours and minutes left, a started minute counted whole like the watch face's countdown. */
fun timeLeftText(from: Instant, to: Instant): String {
    val seconds = Duration.between(from, to).seconds.coerceAtLeast(0)
    val minutes = (seconds + 59) / 60
    return String.format(Locale.US, "%d:%02d", minutes / 60, minutes % 60)
}

fun Context.nameOf(stop: PrayerStop): String = getString(stop.nameRes)

/** "Dhuhr 12:35 · Asr 3:14": the next prayer and the one after it that day. A third would be cut in most slots. */
fun PrayerMoment.comingText(zone: ZoneId, nameOf: (PrayerStop) -> String): String =
    day.filterNot(::isPassed).take(2).joinToString(SEPARATOR) { "${nameOf(it.stop)} ${it.clockText(zone)}" }

/** All of the day on one line, such as "Sunrise 7:36 · Maghrib 5:32". */
fun PrayerMoment.dayText(zone: ZoneId, nameOf: (PrayerStop) -> String): String =
    day.joinToString(SEPARATOR) { "${nameOf(it.stop)} ${it.clockText(zone)}" }

private const val SEPARATOR = " · "
