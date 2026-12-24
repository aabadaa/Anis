package dev.anis.feature.prayertimes.presentation.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.LanguageRepository
import dev.anis.feature.prayertimes.domain.CityRepository
import dev.anis.feature.prayertimes.domain.LocationResult
import dev.anis.feature.prayertimes.domain.LocationSource
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerWidgets
import dev.anis.feature.prayertimes.domain.nearestTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** City, calculation method and asr. Every change redraws the widgets. */
class PrayerSetupViewModel(
    private val repository: PrayerSettingsRepository,
    private val cities: CityRepository,
    private val locationSource: LocationSource,
    private val widgets: PrayerWidgets,
    private val languages: LanguageRepository,
) : ViewModel() {

    private val location = MutableStateFlow(LocationStatus.IDLE)

    val state: StateFlow<PrayerSetupState> = combine(repository.settings, location) { settings, location ->
        PrayerSetupState(settings, settings.city?.nameIn(languages.language), location)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrayerSetupState())

    fun onAction(action: PrayerSetupAction) {
        when (action) {
            PrayerSetupAction.OnUseLocation -> useLocation()
            PrayerSetupAction.OnLocationDenied -> location.value = LocationStatus.DENIED
            is PrayerSetupAction.OnMethodChange -> save { setMethod(action.method) }
            is PrayerSetupAction.OnHanafiAsrChange -> save { setHanafiAsr(action.hanafi) }
        }
    }

    private fun useLocation() {
        if (location.value == LocationStatus.LOCATING) return
        location.value = LocationStatus.LOCATING
        viewModelScope.launch {
            location.value = when (val result = locationSource.locate()) {
                is LocationResult.Found -> {
                    val city = cities.all().nearestTo(result.latitude, result.longitude)
                    if (city != null) {
                        repository.setCity(city)
                        widgets.refresh()
                    }
                    if (city != null) LocationStatus.IDLE else LocationStatus.NOT_FOUND
                }
                LocationResult.TurnedOff -> LocationStatus.TURNED_OFF
                LocationResult.NotFound -> LocationStatus.NOT_FOUND
            }
        }
    }

    private fun save(change: suspend PrayerSettingsRepository.() -> Unit) {
        viewModelScope.launch {
            repository.change()
            widgets.refresh()
        }
    }
}
