package dev.anis.feature.prayertimes.domain

import java.time.Duration
import java.time.Instant

/** The prayers around an instant. */
data class PrayerMoment(
    val previous: PrayerTime,
    val next: PrayerTime,
    /** The six times, or those asked for, of [next]'s date: after isha that is already tomorrow. */
    val day: List<PrayerTime>,
) {
    /** How much of the time from [previous] to [next] has passed at [instant], 0 to 1. */
    fun progressAt(instant: Instant): Float {
        val whole = Duration.between(previous.at, next.at).toMillis()
        if (whole <= 0) return 1f
        return (Duration.between(previous.at, instant).toMillis().toFloat() / whole).coerceIn(0f, 1f)
    }

    /** Whether [time], one of [day], is behind us. */
    fun isPassed(time: PrayerTime): Boolean = time.at < next.at
}

/** A stretch of time during which a widget shows the same thing. [end] is not part of it. */
data class PrayerSlot(val start: Instant, val end: Instant, val moment: PrayerMoment) {
    /** For a ring that cannot move by itself: the progress half way through the slot. */
    val progress: Float get() = moment.progressAt(start.plus(Duration.between(start, end).dividedBy(2)))
}

/**
 * Which prayer comes next, and what the widgets show over the coming days. Everything is worked
 * out from the settings and the clock each time, so nothing here can go out of date.
 */
class PrayerSchedule(private val calculator: PrayerCalculator) {

    /** Null until there is a city. */
    fun momentAt(instant: Instant, settings: PrayerSettings): PrayerMoment? {
        val times = timesBetween(instant, instant, settings)
        val next = times.indexOfFirst { it.at > instant }
        return if (next > 0) momentOf(times, next) else null
    }

    /**
     * Back-to-back slots from [now] until at least [ahead] later, changing at every prayer. Each
     * prayer's slot is cut into [pieces] equal ones. The first slot has already begun. With fewer
     * [stops] the others are left out as if they did not exist.
     */
    fun slots(
        now: Instant,
        settings: PrayerSettings,
        ahead: Duration = WIDGETS_AHEAD,
        pieces: Int = 1,
        stops: Set<PrayerStop> = PrayerStop.entries.toSet(),
    ): List<PrayerSlot> {
        val end = now.plus(ahead)
        val times = timesBetween(now, end, settings).filter { it.stop in stops }
        val first = times.indexOfFirst { it.at > now }
        if (first <= 0) return emptyList()
        return (first..times.lastIndex)
            .takeWhile { times[it - 1].at < end }
            .flatMap { index -> momentOf(times, index).cutInto(pieces) }
            .filter { it.end > now }
    }

    private fun momentOf(times: List<PrayerTime>, next: Int) =
        PrayerMoment(times[next - 1], times[next], times.filter { it.date == times[next].date })

    private fun PrayerMoment.cutInto(pieces: Int): List<PrayerSlot> {
        val length = Duration.between(previous.at, next.at)
        val edges = (0..pieces).map { previous.at.plus(length.multipliedBy(it.toLong()).dividedBy(pieces.toLong())) }
        return edges.zipWithNext { start, end -> PrayerSlot(start, end, this) }
    }

    /** Whole days around the period: the last time before [from] and the first after [to] are always in. */
    private fun timesBetween(from: Instant, to: Instant, settings: PrayerSettings): List<PrayerTime> {
        val city = settings.city ?: return emptyList()
        val firstDay = from.atZone(city.zone).toLocalDate().minusDays(1)
        val lastDay = to.atZone(city.zone).toLocalDate().plusDays(2)
        return generateSequence(firstDay) { it.plusDays(1) }
            .takeWhile { it <= lastDay }
            .flatMap { calculator.timesOf(it, city, settings.method, settings.hanafiAsr) }
            .sortedBy { it.at }
            // Two stops in the same minute would make an empty slot.
            .distinctBy { it.at }
            .toList()
    }

    companion object {
        /** How far ahead the widgets are given their content: a late refresh still finds the right prayer. */
        val WIDGETS_AHEAD: Duration = Duration.ofHours(48)
    }
}
