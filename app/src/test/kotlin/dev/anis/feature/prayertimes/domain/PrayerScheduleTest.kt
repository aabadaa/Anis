package dev.anis.feature.prayertimes.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.each
import assertk.assertions.hasSize
import assertk.assertions.isBetween
import assertk.assertions.isCloseTo
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isNull
import dev.anis.feature.prayertimes.Damascus
import dev.anis.feature.prayertimes.London
import dev.anis.feature.prayertimes.data.AdhanPrayerCalculator
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class PrayerScheduleTest {

    private val calculator = AdhanPrayerCalculator()
    private val schedule = PrayerSchedule(calculator)
    private val settings = PrayerSettings(Damascus)
    private val today = LocalDate.of(2026, 12, 24)

    private fun damascus(text: String): Instant = LocalDateTime.parse(text).atZone(Damascus.zone).toInstant()
    private fun moment(text: String) = schedule.momentAt(damascus(text), settings)!!

    @Test
    fun `mid-morning, dhuhr is next after sunrise`() {
        val moment = moment("2026-12-24T09:07:31")
        assertThat(moment.previous.stop).isEqualTo(PrayerStop.SUNRISE)
        assertThat(moment.next.stop).isEqualTo(PrayerStop.DHUHR)
        assertThat(moment.day.filter(moment::isPassed).map { it.stop }).containsExactly(PrayerStop.FAJR, PrayerStop.SUNRISE)
    }

    @Test
    fun `after isha, tomorrow's fajr is next with tomorrow's times`() {
        val moment = moment("2026-12-24T21:00:00")
        assertThat(moment.previous.stop).isEqualTo(PrayerStop.ISHA)
        assertThat(moment.next.stop to moment.next.date).isEqualTo(PrayerStop.FAJR to today.plusDays(1))
        assertThat(moment.day).isEqualTo(calculator.timesOf(today.plusDays(1), Damascus, settings.method, false))
        assertThat(moment.day.filter(moment::isPassed)).isEmpty()
    }

    @Test
    fun `after midnight, before fajr, the previous one is yesterday's isha`() {
        val moment = moment("2026-12-25T02:00:00")
        assertThat(moment.previous.stop to moment.previous.date).isEqualTo(PrayerStop.ISHA to today)
        assertThat(moment.next.stop to moment.next.date).isEqualTo(PrayerStop.FAJR to today.plusDays(1))
    }

    @Test
    fun `at the very moment of a prayer, the one after it is next`() {
        val dhuhr = moment("2026-12-24T09:00:00").next
        val moment = schedule.momentAt(dhuhr.at, settings)!!
        assertThat(moment.previous).isEqualTo(dhuhr)
        assertThat(moment.next.stop).isEqualTo(PrayerStop.ASR)
        assertThat(moment.progressAt(dhuhr.at)).isEqualTo(0f)
    }

    @Test
    fun `progress runs from 0 to 1 between two prayers`() {
        val moment = moment("2026-12-24T09:00:00")
        val half = moment.previous.at.plus(Duration.between(moment.previous.at, moment.next.at).dividedBy(2))
        assertThat(moment.progressAt(half)).isCloseTo(0.5f, 0.001f)
        assertThat(moment.progressAt(moment.next.at)).isEqualTo(1f)
    }

    @Test
    fun `no city, no times`() {
        assertThat(schedule.momentAt(damascus("2026-12-24T09:00:00"), PrayerSettings())).isNull()
        assertThat(schedule.slots(damascus("2026-12-24T09:00:00"), PrayerSettings())).isEmpty()
    }

    @Test
    fun `slots follow each other with no gap and cover the next two days`() {
        listOf(1, 6).forEach { pieces ->
            val now = damascus("2026-12-24T21:00:00")
            val slots = schedule.slots(now, settings, pieces = pieces)
            assertThat(slots.first().start).isLessThanOrEqualTo(now)
            assertThat(slots.first().end).isGreaterThan(now)
            assertThat(slots.last().end).isGreaterThanOrEqualTo(now.plus(Duration.ofHours(48)))
            slots.zipWithNext().forEach { (a, b) -> assertThat(b.start).isEqualTo(a.end) }
            assertThat(slots.map { it.progress }).each { it.isBetween(0f, 1f) }
        }
    }

    @Test
    fun `every slot across midnight shows what a fresh calculation would`() {
        val now = damascus("2026-12-24T17:00:00")
        val slots = schedule.slots(now, settings, pieces = 6)
        slots.forEach { slot ->
            val at = maxOf(slot.start, now)
            assertThat(slot.moment).isEqualTo(schedule.momentAt(at, settings))
            assertThat(slot.moment.day).isEqualTo(
                calculator.timesOf(slot.moment.next.date, Damascus, settings.method, false),
            )
        }
        assertThat(slots.map { it.moment.next.date }.distinct())
            .containsExactly(today, today.plusDays(1), today.plusDays(2))
    }

    @Test
    fun `a week without opening Anis, each refresh starts from its own day`() {
        // Only the saved settings and the clock go in, as after a reboot.
        (0L..7L).forEach { days ->
            val now = damascus("2026-12-24T13:00:00").plus(Duration.ofDays(days))
            val first = PrayerSchedule(AdhanPrayerCalculator()).slots(now, settings).first()
            assertThat(first.moment.next.stop).isEqualTo(PrayerStop.ASR)
            assertThat(first.moment.next.date).isEqualTo(today.plusDays(days))
        }
    }

    @Test
    fun `slots stay whole over a clock change`() {
        val now = LocalDateTime.parse("2027-03-27T20:00:00").atZone(London.zone).toInstant()
        val slots = schedule.slots(now, PrayerSettings(London))
        slots.zipWithNext().forEach { (a, b) -> assertThat(b.start).isEqualTo(a.end) }
        assertThat(slots.first { it.moment.next.date == LocalDate.of(2027, 3, 28) }.moment.day).hasSize(6)
    }

    @Test
    fun `there is always a next prayer, in any place and season`() {
        val places = listOf(
            Damascus,
            City("Auckland", null, "NZ", -36.85, 174.76, ZoneId.of("Pacific/Auckland")),
            City("Honolulu", null, "US", 21.31, -157.86, ZoneId.of("Pacific/Honolulu")),
            City("Murmansk", null, "RU", 68.98, 33.09, ZoneId.of("Europe/Moscow")),
            City("Ushuaia", null, "AR", -54.81, -68.31, ZoneId.of("America/Argentina/Ushuaia")),
        )
        places.forEach { city ->
            (0L until 365L step 5).forEach { day ->
                (0L until 24L step 3).forEach { hour ->
                    val at = damascus("2026-12-24T00:00:00").plus(Duration.ofDays(day)).plus(Duration.ofHours(hour))
                    val moment = schedule.momentAt(at, PrayerSettings(city))!!
                    assertThat(moment.previous.at).isLessThanOrEqualTo(at)
                    assertThat(moment.next.at).isGreaterThan(at)
                }
            }
        }
    }

    @Test
    fun `slots of only some of the times stay back to back`() {
        val sun = setOf(PrayerStop.SUNRISE, PrayerStop.MAGHRIB)
        val now = damascus("2026-12-24T09:00:00")
        val slots = schedule.slots(now, settings, stops = sun)
        slots.zipWithNext().forEach { (a, b) -> assertThat(b.start).isEqualTo(a.end) }
        assertThat(slots.last().end).isGreaterThanOrEqualTo(now.plus(Duration.ofHours(48)))
        assertThat(slots.flatMap { it.moment.day }.map { it.stop }.toSet()).isEqualTo(sun)
    }
}
