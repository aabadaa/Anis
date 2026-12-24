package dev.anis.feature.prayertimes.presentation.setup

import dev.anis.feature.prayertimes.domain.PrayerMethod

sealed interface PrayerSetupAction {
    /** The location permission is granted; find the nearest city. */
    data object OnUseLocation : PrayerSetupAction
    data object OnLocationDenied : PrayerSetupAction

    /** Null for the method of the city's country. */
    data class OnMethodChange(val method: PrayerMethod?) : PrayerSetupAction
    data class OnHanafiAsrChange(val hanafi: Boolean) : PrayerSetupAction
}
