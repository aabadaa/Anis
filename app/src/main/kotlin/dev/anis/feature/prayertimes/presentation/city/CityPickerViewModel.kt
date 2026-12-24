package dev.anis.feature.prayertimes.presentation.city

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.AppLanguage
import dev.anis.core.domain.LanguageRepository
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.CityRepository
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerWidgets
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.text.Collator
import java.time.ZoneId
import java.util.Locale

object CityNavArgs {
    const val COUNTRY = "country"
}

data class Country(val code: String, val name: String)

/** [countries] on the first screen, [cities] on the second. */
data class CityPickerState(
    val language: AppLanguage,
    val countries: List<Country> = emptyList(),
    val cities: List<City> = emptyList(),
    val currentCity: City? = null,
)

sealed interface CityPickerEvent {
    data object Done : CityPickerEvent
}

/**
 * Lists the countries by name, those in the watch's time zone on top as the likely ones, or, with a
 * country in the route, its cities, the largest first.
 * Saves the city first, then asks to go back, so leaving cannot cancel the write.
 */
class CityPickerViewModel(
    savedStateHandle: SavedStateHandle,
    private val cities: CityRepository,
    private val repository: PrayerSettingsRepository,
    private val widgets: PrayerWidgets,
    languages: LanguageRepository,
    private val watchZone: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {

    private val _state = MutableStateFlow(CityPickerState(languages.language))
    val state: StateFlow<CityPickerState> = _state.asStateFlow()

    private val eventChannel = Channel<CityPickerEvent>(Channel.BUFFERED)
    val events: Flow<CityPickerEvent> = eventChannel.receiveAsFlow()

    init {
        val country = savedStateHandle.get<String>(CityNavArgs.COUNTRY)
        viewModelScope.launch {
            val base = CityPickerState(languages.language, currentCity = repository.settings.first().city)
            val all = cities.all()
            _state.value = if (country == null) {
                base.copy(countries = all.countriesIn(Locale.forLanguageTag(languages.language.tag)))
            } else {
                base.copy(cities = all.filter { it.country == country })
            }
        }
    }

    fun onCityClick(city: City) {
        viewModelScope.launch {
            repository.setCity(city)
            widgets.refresh()
            eventChannel.send(CityPickerEvent.Done)
        }
    }

    private fun List<City>.countriesIn(locale: Locale): List<Country> {
        val near = filter { it.zone == watchZone }.map { it.country }.toSet()
        return map { it.country }.distinct()
            .map { Country(it, Locale.Builder().setRegion(it).build().getDisplayCountry(locale)) }
            .sortedWith(compareBy<Country> { it.code !in near }.thenBy(Collator.getInstance(locale)) { it.name })
    }
}
