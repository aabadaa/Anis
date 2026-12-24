package dev.anis.feature.prayertimes.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import dev.anis.core.domain.AppLanguage
import dev.anis.feature.prayertimes.Damascus
import dev.anis.feature.prayertimes.London
import dev.anis.feature.prayertimes.Makkah
import dev.anis.feature.prayertimes.data.AdhanPrayerCalculator
import dev.anis.feature.prayertimes.domain.LocationResult
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.presentation.city.CityNavArgs
import dev.anis.feature.prayertimes.presentation.city.CityPickerEvent
import dev.anis.feature.prayertimes.presentation.city.CityPickerViewModel
import dev.anis.feature.prayertimes.presentation.setup.LocationStatus
import dev.anis.feature.prayertimes.presentation.setup.PrayerSetupAction
import dev.anis.feature.prayertimes.presentation.setup.PrayerSetupViewModel
import dev.anis.feature.prayertimes.presentation.times.PrayerTimesState
import dev.anis.feature.prayertimes.presentation.times.PrayerTimesViewModel
import dev.anis.testing.FakeCityRepository
import dev.anis.testing.FakeLanguageRepository
import dev.anis.testing.FakePrayerSettingsRepository
import dev.anis.testing.FakePrayerWidgets
import dev.anis.testing.MainDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerViewModelsTest {

    @JvmField
    @RegisterExtension
    val main = MainDispatcherExtension()

    private val cities = FakeCityRepository(listOf(Damascus, London, Makkah))
    private val widgets = FakePrayerWidgets()

    private fun setup(repository: FakePrayerSettingsRepository, location: LocationResult) =
        PrayerSetupViewModel(repository, cities, { location }, widgets, FakeLanguageRepository())

    @Test
    fun `no city is assumed`() = runTest(main.dispatcher) {
        val vm = PrayerTimesViewModel(FakePrayerSettingsRepository(), PrayerSchedule(AdhanPrayerCalculator()), FakeLanguageRepository())
        vm.state.test { assertThat(expectMostRecentItem()).isEqualTo(PrayerTimesState.NoCity) }
    }

    @Test
    fun `an open screen moves to the next prayer by itself`() = runTest(main.dispatcher) {
        val start = LocalDateTime.of(2026, 12, 24, 12, 30).atZone(Damascus.zone).toInstant()
        val vm = PrayerTimesViewModel(
            FakePrayerSettingsRepository(PrayerSettings(Damascus)),
            PrayerSchedule(AdhanPrayerCalculator()),
            FakeLanguageRepository(),
            now = { start.plusMillis(currentTime) },
        )
        vm.state.test {
            val before = expectMostRecentItem() as PrayerTimesState.Times
            assertThat(before.cityName).isEqualTo("دمشق")
            assertThat(before.moment.next.stop).isEqualTo(PrayerStop.DHUHR)
            assertThat((awaitItem() as PrayerTimesState.Times).moment.next.stop).isEqualTo(PrayerStop.ASR)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `the watch's position becomes the nearest city at that very place`() = runTest(main.dispatcher) {
        val repository = FakePrayerSettingsRepository()
        setup(repository, LocationResult.Found(33.6, 36.3)).onAction(PrayerSetupAction.OnUseLocation)
        assertThat(repository.flow.value.city).isEqualTo(Damascus.copy(latitude = 33.6, longitude = 36.3))
        assertThat(widgets.refreshes).isEqualTo(1)
    }

    @Test
    fun `without a position the city stays unset and the screen says why`() = runTest(main.dispatcher) {
        val cases = mapOf(
            LocationResult.TurnedOff to LocationStatus.TURNED_OFF,
            LocationResult.NotFound to LocationStatus.NOT_FOUND,
        )
        cases.forEach { (result, status) ->
            val repository = FakePrayerSettingsRepository()
            val vm = setup(repository, result)
            vm.onAction(PrayerSetupAction.OnUseLocation)
            vm.state.test { assertThat(expectMostRecentItem().location).isEqualTo(status) }
            assertThat(repository.flow.value.city).isNull()
        }
        val vm = setup(FakePrayerSettingsRepository(), LocationResult.NotFound)
        vm.onAction(PrayerSetupAction.OnLocationDenied)
        vm.state.test { assertThat(expectMostRecentItem().location).isEqualTo(LocationStatus.DENIED) }
    }

    @Test
    fun `method and asr are saved and redraw the widgets`() = runTest(main.dispatcher) {
        val repository = FakePrayerSettingsRepository(PrayerSettings(Damascus))
        val vm = setup(repository, LocationResult.NotFound)
        vm.onAction(PrayerSetupAction.OnMethodChange(PrayerMethod.EGYPTIAN))
        vm.onAction(PrayerSetupAction.OnHanafiAsrChange(true))
        assertThat(repository.flow.value).isEqualTo(PrayerSettings(Damascus, PrayerMethod.EGYPTIAN, hanafiAsr = true))
        vm.onAction(PrayerSetupAction.OnMethodChange(null))
        assertThat(repository.flow.value.chosenMethod).isNull()
        assertThat(widgets.refreshes).isEqualTo(3)
    }

    @Test
    fun `picking a country, then a city`() = runTest(main.dispatcher) {
        val repository = FakePrayerSettingsRepository()
        val languages = FakeLanguageRepository(AppLanguage.ENGLISH)
        fun countriesIn(zone: String) =
            CityPickerViewModel(SavedStateHandle(), cities, repository, widgets, languages, ZoneId.of(zone))
                .state.value.countries.map { it.name }
        assertThat(countriesIn("Asia/Tokyo")).containsExactly("Saudi Arabia", "Syria", "United Kingdom")
        assertThat(countriesIn("Europe/London")).containsExactly("United Kingdom", "Saudi Arabia", "Syria")

        val inSyria = CityPickerViewModel(SavedStateHandle(mapOf(CityNavArgs.COUNTRY to "SY")), cities, repository, widgets, languages)
        assertThat(inSyria.state.value.cities).containsExactly(Damascus)
        inSyria.events.test {
            inSyria.onCityClick(Damascus)
            assertThat(awaitItem()).isEqualTo(CityPickerEvent.Done)
        }
        assertThat(repository.flow.value.city).isEqualTo(Damascus)
        assertThat(widgets.refreshes).isEqualTo(1)
    }
}
