package dev.anis.feature.reminders.domain

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.random.Random

/** When each reminder comes next. Plain functions of the clock, so they are easy to test. */
object ReminderTimes {

    /** Gap kept between two random reminders when the hours allow it. */
    private const val MIN_GAP_MINUTES = 10L

    /** The first time after [now] that the clock shows [time]. */
    fun nextDaily(now: LocalDateTime, time: LocalTime): LocalDateTime {
        val today = now.toLocalDate().atTime(time)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    /** The first random reminder after [now]. */
    fun nextRandom(now: LocalDateTime, settings: ReminderSettings): LocalDateTime {
        val today = now.toLocalDate()
        // Yesterday's window can run past midnight into today.
        return (-1L..1L).asSequence()
            .flatMap { randomTimes(today.plusDays(it), settings).asSequence() }
            .first { it.isAfter(now) }
    }

    /**
     * The random reminders of [date], spread over the window from [ReminderSettings.randomFrom] to
     * [ReminderSettings.randomTo] (past midnight when the end is earlier than the start). The window
     * is cut into equal slots, one reminder somewhere in each, so they never bunch up. The draw is
     * seeded by the date: the same day always gives the same times, and nothing needs saving.
     */
    fun randomTimes(date: LocalDate, settings: ReminderSettings): List<LocalDateTime> {
        val count = settings.randomPerDay.coerceIn(ReminderSettings.MIN_PER_DAY, ReminderSettings.MAX_PER_DAY)
        val start = date.atTime(settings.randomFrom)
        var span = Duration.between(settings.randomFrom, settings.randomTo).toMinutes()
        if (span <= 0) span += 24 * 60
        val slot = span / count
        val gap = minOf(MIN_GAP_MINUTES, slot / 2)
        val random = Random(date.toEpochDay())
        return (0 until count).map { i ->
            val offset = if (slot - gap > 0) random.nextLong(slot - gap) else 0L
            start.plusMinutes(i * slot + offset)
        }
    }
}
