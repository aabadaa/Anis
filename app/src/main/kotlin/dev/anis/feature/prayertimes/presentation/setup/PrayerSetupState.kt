package dev.anis.feature.prayertimes.presentation.setup

import dev.anis.feature.prayertimes.domain.PrayerSettings

data class PrayerSetupState(
    val settings: PrayerSettings = PrayerSettings(),
    val cityName: String? = null,
    val location: LocationStatus = LocationStatus.IDLE,
)

enum class LocationStatus { IDLE, LOCATING, DENIED, TURNED_OFF, NOT_FOUND }
