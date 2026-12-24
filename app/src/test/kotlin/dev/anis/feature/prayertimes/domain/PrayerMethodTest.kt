package dev.anis.feature.prayertimes.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import dev.anis.feature.prayertimes.Damascus
import org.junit.jupiter.api.Test

class PrayerMethodTest {

    @Test
    fun `each country gets its own method`() {
        val expected = mapOf(
            PrayerMethod.UMM_AL_QURA to "SA",
            PrayerMethod.DUBAI to "AE",
            PrayerMethod.QATAR to "QA",
            PrayerMethod.KUWAIT to "KW",
            PrayerMethod.EGYPTIAN to "EG SD LY SO",
            PrayerMethod.KARACHI to "PK IN BD AF LK",
            PrayerMethod.SINGAPORE to "SG MY ID BN",
            PrayerMethod.TURKEY to "TR",
            PrayerMethod.NORTH_AMERICA to "US CA",
            PrayerMethod.MUSLIM_WORLD_LEAGUE to "SY GB IR",
        )
        expected.forEach { (method, countries) ->
            countries.split(" ").forEach { assertThat(PrayerMethod.forCountry(it), it).isEqualTo(method) }
        }
    }

    @Test
    fun `a chosen method wins over the country's`() {
        assertThat(PrayerSettings(Damascus).method).isEqualTo(PrayerMethod.MUSLIM_WORLD_LEAGUE)
        assertThat(PrayerSettings(Damascus, PrayerMethod.EGYPTIAN).method).isEqualTo(PrayerMethod.EGYPTIAN)
    }
}
