package dev.anis.feature.prayertimes.widget

import assertk.assertThat
import assertk.assertions.isEqualTo
import dev.anis.feature.prayertimes.Damascus
import dev.anis.feature.prayertimes.data.AdhanPrayerCalculator
import dev.anis.feature.prayertimes.domain.PrayerMoment
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.domain.PrayerTime
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

class PrayerTextTest {

    @Test
    fun `clock and countdown keep Western digits in an Arabic locale`() {
        val before = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"))
        try {
            val at = LocalDateTime.of(2026, 12, 24, 17, 32).atZone(Damascus.zone).toInstant()
            assertThat(PrayerTime(PrayerStop.MAGHRIB, LocalDate.of(2026, 12, 24), at).clockText(Damascus.zone)).isEqualTo("5:32")
            assertThat(timeLeftText(at.minusSeconds(3 * 3600 + 27 * 60 + 29), at)).isEqualTo("3:28")
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun `a started minute counts whole`() {
        val at = Instant.ofEpochSecond(1_000_000)
        assertThat(timeLeftText(at.minusSeconds(3600), at)).isEqualTo("1:00")
        assertThat(timeLeftText(at.minusSeconds(1), at)).isEqualTo("0:01")
        assertThat(timeLeftText(at, at)).isEqualTo("0:00")
    }

    private val schedule = PrayerSchedule(AdhanPrayerCalculator())
    private val names = { stop: PrayerStop -> stop.name.lowercase() }

    private fun slot(clock: String, stops: Set<PrayerStop>): PrayerMoment =
        schedule.slots(LocalDateTime.parse("2026-12-24T$clock").atZone(Damascus.zone).toInstant(), PrayerSettings(Damascus), stops = stops)
            .first().moment

    @Test
    fun `sunrise and sunset, tomorrow's once the sun is down`() {
        val sun = setOf(PrayerStop.SUNRISE, PrayerStop.MAGHRIB)
        assertThat(slot("09:07", sun).dayText(Damascus.zone, names)).isEqualTo("sunrise 7:36 · maghrib 5:32")
        assertThat(slot("09:07", sun).next.stop).isEqualTo(PrayerStop.MAGHRIB)
        assertThat(slot("18:00", sun).dayText(Damascus.zone, names)).isEqualTo("sunrise 7:37 · maghrib 5:33")
        assertThat(slot("18:00", sun).next.stop).isEqualTo(PrayerStop.SUNRISE)
    }

    @Test
    fun `the coming prayers of the day, without sunrise`() {
        val prayers = PrayerStop.entries.toSet() - PrayerStop.SUNRISE
        assertThat(slot("06:30", prayers).comingText(Damascus.zone, names)).isEqualTo("dhuhr 12:35 · asr 3:14")
        assertThat(slot("18:00", prayers).comingText(Damascus.zone, names)).isEqualTo("isha 6:56")
        assertThat(slot("21:00", prayers).comingText(Damascus.zone, names)).isEqualTo("fajr 6:08 · dhuhr 12:36")
    }
}
