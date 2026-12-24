package dev.anis.feature.prayertimes.data

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isNotEqualTo
import dev.anis.feature.prayertimes.Damascus
import dev.anis.feature.prayertimes.London
import dev.anis.feature.prayertimes.Makkah
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerStop
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.abs

class AdhanPrayerCalculatorTest {

    private val calculator = AdhanPrayerCalculator()

    private fun local(date: LocalDate, city: City, method: PrayerMethod, hanafi: Boolean = false) =
        calculator.timesOf(date, city, method, hanafi).map { it.at.atZone(city.zone).toLocalTime() }

    @Test
    fun `Damascus on 24 December 2026`() {
        val expected = listOf("06:07", "07:36", "12:35", "15:14", "17:32", "18:56").map(LocalTime::parse)
        val actual = local(LocalDate.of(2026, 12, 24), Damascus, PrayerMethod.MUSLIM_WORLD_LEAGUE)
        assertThat(actual).hasSize(6)
        expected.zip(actual).forEach { (want, got) ->
            assertThat(abs(Duration.between(want, got).toMinutes())).isLessThanOrEqualTo(1L)
        }
    }

    @Test
    fun `Hanafi asr is later and changes nothing else`() {
        val date = LocalDate.of(2026, 12, 24)
        val standard = local(date, Damascus, PrayerMethod.MUSLIM_WORLD_LEAGUE)
        val hanafi = local(date, Damascus, PrayerMethod.MUSLIM_WORLD_LEAGUE, hanafi = true)
        val asr = PrayerStop.ASR.ordinal
        assertThat(hanafi[asr]).isGreaterThan(standard[asr])
        assertThat(hanafi.filterIndexed { i, _ -> i != asr }).isEqualTo(standard.filterIndexed { i, _ -> i != asr })
    }

    @Test
    fun `clocks going forward move the times an hour`() {
        val before = local(LocalDate.of(2027, 3, 27), London, PrayerMethod.MUSLIM_WORLD_LEAGUE)
        val after = local(LocalDate.of(2027, 3, 28), London, PrayerMethod.MUSLIM_WORLD_LEAGUE)
        val moved = Duration.between(before[PrayerStop.DHUHR.ordinal], after[PrayerStop.DHUHR.ordinal]).toMinutes()
        assertThat(abs(moved - 60)).isLessThanOrEqualTo(1L)
    }

    @Test
    fun `Umm al-Qura isha is 90 minutes after maghrib and 120 in Ramadan`() {
        fun gap(date: LocalDate): Long {
            val times = local(date, Makkah, PrayerMethod.UMM_AL_QURA)
            return Duration.between(times[PrayerStop.MAGHRIB.ordinal], times[PrayerStop.ISHA.ordinal]).toMinutes()
        }
        assertThat(gap(LocalDate.of(2026, 12, 24))).isEqualTo(90L)
        // 1448-09-10
        assertThat(gap(LocalDate.of(2027, 2, 17))).isEqualTo(120L)
    }

    @Test
    fun `a city inside the polar circle has six times all year`() {
        val murmansk = City("Murmansk", null, "RU", 68.97917, 33.09251, ZoneId.of("Europe/Moscow"))
        listOf(LocalDate.of(2026, 12, 21), LocalDate.of(2027, 6, 21)).forEach { date ->
            assertThat(calculator.timesOf(date, murmansk, PrayerMethod.MUSLIM_WORLD_LEAGUE, false)).hasSize(6)
        }
    }

    @Test
    fun `methods give different times`() {
        val date = LocalDate.of(2026, 12, 24)
        assertThat(local(date, Damascus, PrayerMethod.EGYPTIAN))
            .isNotEqualTo(local(date, Damascus, PrayerMethod.MUSLIM_WORLD_LEAGUE))
    }
}
