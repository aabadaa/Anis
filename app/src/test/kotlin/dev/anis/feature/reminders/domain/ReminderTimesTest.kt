package dev.anis.feature.reminders.domain

import assertk.assertThat
import assertk.assertions.each
import assertk.assertions.hasSize
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderTimesTest {

    private val day = LocalDate.of(2026, 12, 18)

    @Test
    fun `daily reminder later today`() {
        val next = ReminderTimes.nextDaily(day.atTime(5, 0), LocalTime.of(6, 30))
        assertThat(next).isEqualTo(day.atTime(6, 30))
    }

    @Test
    fun `daily reminder at or past its time moves to tomorrow`() {
        assertThat(ReminderTimes.nextDaily(day.atTime(6, 30), LocalTime.of(6, 30))).isEqualTo(day.plusDays(1).atTime(6, 30))
        assertThat(ReminderTimes.nextDaily(day.atTime(20, 0), LocalTime.of(6, 30))).isEqualTo(day.plusDays(1).atTime(6, 30))
    }

    @Test
    fun `random times fall inside the hours and keep apart`() {
        val settings = ReminderSettings(randomPerDay = 10, randomFrom = LocalTime.of(9, 0), randomTo = LocalTime.of(21, 0))
        repeat(60) { offset ->
            val date = day.plusDays(offset.toLong())
            val times = ReminderTimes.randomTimes(date, settings)
            assertThat(times).hasSize(10)
            assertThat(times).each { it.isBetween(date.atTime(9, 0), date.atTime(21, 0)) }
            times.zipWithNext().forEach { (a, b) ->
                assertThat(Duration.between(a, b).toMinutes()).isGreaterThanOrEqualTo(10L)
            }
        }
    }

    @Test
    fun `the same day always gives the same times`() {
        val settings = ReminderSettings(randomPerDay = 3)
        assertThat(ReminderTimes.randomTimes(day, settings)).isEqualTo(ReminderTimes.randomTimes(day, settings))
    }

    @Test
    fun `hours that run past midnight`() {
        val settings = ReminderSettings(randomPerDay = 4, randomFrom = LocalTime.of(22, 0), randomTo = LocalTime.of(2, 0))
        val times = ReminderTimes.randomTimes(day, settings)
        assertThat(times).each { it.isBetween(day.atTime(22, 0), day.plusDays(1).atTime(2, 0)) }
    }

    @Test
    fun `next random is the first one after now, else tomorrow's first`() {
        val settings = ReminderSettings(randomPerDay = 3)
        val today = ReminderTimes.randomTimes(day, settings)
        assertThat(ReminderTimes.nextRandom(today[0], settings)).isEqualTo(today[1])
        val late: LocalDateTime = day.atTime(23, 0)
        assertThat(ReminderTimes.nextRandom(late, settings)).isEqualTo(ReminderTimes.randomTimes(day.plusDays(1), settings)[0])
    }
}
