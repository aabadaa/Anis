package dev.anis.feature.prayertimes.presentation.times

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anis.core.domain.LanguageRepository
import dev.anis.feature.prayertimes.domain.PrayerMoment
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

sealed interface PrayerTimesState {
    data object Loading : PrayerTimesState
    data object NoCity : PrayerTimesState
    data class Times(val cityName: String, val zone: ZoneId, val moment: PrayerMoment) : PrayerTimesState
}

/** The day's six times. While the screen is open it moves on by itself when a prayer comes in. */
@OptIn(ExperimentalCoroutinesApi::class)
class PrayerTimesViewModel(
    repository: PrayerSettingsRepository,
    private val schedule: PrayerSchedule,
    private val languages: LanguageRepository,
    private val now: () -> Instant = Instant::now,
) : ViewModel() {

    val state: StateFlow<PrayerTimesState> = repository.settings
        .transformLatest { settings ->
            while (true) {
                val instant = now()
                val state = stateAt(instant, settings)
                emit(state)
                if (state !is PrayerTimesState.Times) break
                // At the next prayer, looking at the clock again at least every minute.
                val left = Duration.between(instant, state.moment.next.at).toMillis()
                delay(left.coerceIn(1L, 60_000L))
            }
        }
        // Stops at once when the screen closes, so coming back starts from the clock.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), PrayerTimesState.Loading)

    private fun stateAt(instant: Instant, settings: PrayerSettings): PrayerTimesState {
        val city = settings.city ?: return PrayerTimesState.NoCity
        val moment = schedule.momentAt(instant, settings) ?: return PrayerTimesState.NoCity
        return PrayerTimesState.Times(city.nameIn(languages.language), city.zone, moment)
    }
}
