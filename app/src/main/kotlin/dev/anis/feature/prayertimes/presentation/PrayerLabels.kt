package dev.anis.feature.prayertimes.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.anis.R
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerStop

@get:StringRes
val PrayerStop.nameRes: Int
    get() = when (this) {
        PrayerStop.FAJR -> R.string.prayer_fajr
        PrayerStop.SUNRISE -> R.string.prayer_sunrise
        PrayerStop.DHUHR -> R.string.prayer_dhuhr
        PrayerStop.ASR -> R.string.prayer_asr
        PrayerStop.MAGHRIB -> R.string.prayer_maghrib
        PrayerStop.ISHA -> R.string.prayer_isha
    }

/** The icon for a watch face to colour. */
@get:DrawableRes
val PrayerStop.iconRes: Int
    get() = when (this) {
        PrayerStop.FAJR -> R.drawable.ic_prayer_fajr
        PrayerStop.SUNRISE -> R.drawable.ic_prayer_sunrise
        PrayerStop.DHUHR -> R.drawable.ic_prayer_dhuhr
        PrayerStop.ASR -> R.drawable.ic_prayer_asr
        PrayerStop.MAGHRIB -> R.drawable.ic_prayer_maghrib
        PrayerStop.ISHA -> R.drawable.ic_prayer_isha
    }

@get:StringRes
val PrayerMethod.nameRes: Int
    get() = when (this) {
        PrayerMethod.MUSLIM_WORLD_LEAGUE -> R.string.prayer_method_mwl
        PrayerMethod.UMM_AL_QURA -> R.string.prayer_method_umm_al_qura
        PrayerMethod.EGYPTIAN -> R.string.prayer_method_egyptian
        PrayerMethod.KARACHI -> R.string.prayer_method_karachi
        PrayerMethod.DUBAI -> R.string.prayer_method_dubai
        PrayerMethod.QATAR -> R.string.prayer_method_qatar
        PrayerMethod.KUWAIT -> R.string.prayer_method_kuwait
        PrayerMethod.SINGAPORE -> R.string.prayer_method_singapore
        PrayerMethod.TURKEY -> R.string.prayer_method_turkey
        PrayerMethod.NORTH_AMERICA -> R.string.prayer_method_north_america
        PrayerMethod.MOONSIGHTING_COMMITTEE -> R.string.prayer_method_moonsighting
    }
