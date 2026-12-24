package dev.anis.feature.prayertimes.data

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerAdjustments
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.PrayerCalculator
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.domain.PrayerTime
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/** The prayer times of adhan-kotlin (Batoul Apps), the same calculation as in Miqat. */
class AdhanPrayerCalculator : PrayerCalculator {

    override fun timesOf(date: LocalDate, city: City, method: PrayerMethod, hanafiAsr: Boolean): List<PrayerTime> {
        val times = calculate(date, city.latitude, city.longitude, method, hanafiAsr)
            // Inside the polar circles the sun may not rise or set that day.
            ?: calculate(date, city.latitude.coerceIn(-LAST_LATITUDE, LAST_LATITUDE), city.longitude, method, hanafiAsr)
            ?: return emptyList()
        fun at(stop: PrayerStop, instant: Instant) = PrayerTime(stop, date, instant.toJavaInstant())
        return listOf(
            at(PrayerStop.FAJR, times.fajr),
            at(PrayerStop.SUNRISE, times.sunrise),
            at(PrayerStop.DHUHR, times.dhuhr),
            at(PrayerStop.ASR, times.asr),
            at(PrayerStop.MAGHRIB, times.maghrib),
            at(PrayerStop.ISHA, times.isha),
        )
    }

    private fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        method: PrayerMethod,
        hanafiAsr: Boolean,
    ): PrayerTimes? {
        val coordinates = Coordinates(latitude, longitude)
        val parameters = method.parameters(date).copy(
            madhab = if (hanafiAsr) Madhab.HANAFI else Madhab.SHAFI,
            highLatitudeRule = HighLatitudeRule.recommendedFor(coordinates),
        )
        return try {
            PrayerTimes(coordinates, DateComponents(date.year, date.monthValue, date.dayOfMonth), parameters)
        } catch (_: IllegalStateException) {
            null
        }
    }

    private fun PrayerMethod.parameters(date: LocalDate): CalculationParameters = when (this) {
        PrayerMethod.MUSLIM_WORLD_LEAGUE -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        PrayerMethod.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA.parameters.let {
            // In Ramadan, Umm al-Qura puts isha two hours after maghrib instead of an hour and a half.
            if (date.isRamadan()) it.copy(methodAdjustments = PrayerAdjustments(isha = 30)) else it
        }
        PrayerMethod.EGYPTIAN -> CalculationMethod.EGYPTIAN.parameters
        PrayerMethod.KARACHI -> CalculationMethod.KARACHI.parameters
        PrayerMethod.DUBAI -> CalculationMethod.DUBAI.parameters
        PrayerMethod.QATAR -> CalculationMethod.QATAR.parameters
        PrayerMethod.KUWAIT -> CalculationMethod.KUWAIT.parameters
        PrayerMethod.SINGAPORE -> CalculationMethod.SINGAPORE.parameters
        PrayerMethod.TURKEY -> CalculationMethod.TURKEY.parameters
        PrayerMethod.NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA.parameters
        PrayerMethod.MOONSIGHTING_COMMITTEE -> CalculationMethod.MOON_SIGHTING_COMMITTEE.parameters
    }

    /** By the Umm al-Qura calendar, which is the one java.time has. */
    private fun LocalDate.isRamadan(): Boolean = HijrahDate.from(this).get(ChronoField.MONTH_OF_YEAR) == RAMADAN

    private companion object {
        const val RAMADAN = 9

        /** Just outside the polar circles, where the sun rises and sets every day. */
        const val LAST_LATITUDE = 65.0
    }
}
