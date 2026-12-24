package dev.anis.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import dev.anis.core.presentation.LocalAmbient
import dev.anis.core.presentation.theme.AnisTheme
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.AdhkarNavArgs
import dev.anis.feature.adhkar.presentation.counter.DhikrCounterRoot
import dev.anis.feature.adhkar.presentation.session.SessionRoot
import dev.anis.feature.home.presentation.HomeRoot
import dev.anis.feature.prayertimes.presentation.city.CityNavArgs
import dev.anis.feature.prayertimes.presentation.city.CityRoot
import dev.anis.feature.prayertimes.presentation.city.CountryRoot
import dev.anis.feature.prayertimes.presentation.method.PrayerMethodRoot
import dev.anis.feature.prayertimes.presentation.setup.PrayerSetupRoot
import dev.anis.feature.prayertimes.presentation.times.PrayerTimesRoot
import dev.anis.feature.reminders.domain.ReminderTimeField
import dev.anis.feature.reminders.presentation.ReminderNavArgs
import dev.anis.feature.reminders.presentation.RemindersRoot
import dev.anis.feature.reminders.presentation.count.RandomCountRoot
import dev.anis.feature.reminders.presentation.time.ReminderTimeRoot
import dev.anis.feature.settings.presentation.SettingsRoot
import dev.anis.feature.settings.presentation.sensitivity.PinchSensitivityRoot
import dev.anis.feature.tasbih.presentation.buzz.TasbihBuzzRoot
import dev.anis.feature.tasbih.presentation.counter.TasbihRoot
import dev.anis.feature.tasbih.presentation.phrase.TasbihPhraseRoot
import dev.anis.feature.updates.presentation.UpdateRoot
import org.koin.androidx.compose.koinViewModel

/** String routes; their arguments reach each ViewModel through its SavedStateHandle. */
private object Routes {
    const val HOME = "home"
    const val SESSION = "session/{${AdhkarNavArgs.SESSION}}"
    const val COUNTER = "counter/{${AdhkarNavArgs.SESSION}}/{${AdhkarNavArgs.INDEX}}"
    const val TASBIH = "tasbih"
    const val TASBIH_PHRASE = "tasbih/phrase"
    const val TASBIH_BUZZ = "tasbih/buzz"
    const val SETTINGS = "settings"
    const val PINCH_SENSITIVITY = "settings/pinch"
    const val UPDATES = "settings/updates"
    const val REMINDERS = "settings/reminders"
    const val REMINDER_TIME = "settings/reminders/time/{${ReminderNavArgs.FIELD}}"
    const val REMINDER_COUNT = "settings/reminders/count"

    const val PRAYER_TIMES = "prayers"
    const val PRAYER_SETUP = "prayers/setup"
    const val PRAYER_METHOD = "prayers/method"
    const val PRAYER_COUNTRY = "prayers/city"
    const val PRAYER_CITY = "prayers/city/{${CityNavArgs.COUNTRY}}"

    fun prayerCity(country: String) = "prayers/city/$country"
    fun session(session: Session) = "session/${session.name}"
    fun counter(session: Session, index: Int) = "counter/${session.name}/$index"
    fun reminderTime(field: ReminderTimeField) = "settings/reminders/time/${field.name}"
}

/** [link] is the screen a notification or a widget asked for, opened over the home screen. */
@Composable
fun AnisApp(link: AppLink.Target? = null) {
    AnisTheme {
        AppScaffold {
            val navController = rememberSwipeDismissableNavController()
            // Saved, so a recreated activity opens the link only if the first one never got to it, as
            // on the very first start, where switching to Arabic recreates the activity at once.
            var linkOpened by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(link) {
                if (linkOpened) return@LaunchedEffect
                linkOpened = true
                when (link) {
                    is AppLink.Target.OpenSession -> navController.navigate(Routes.session(link.session))
                    is AppLink.Target.OpenTasbih -> navController.navigate(Routes.TASBIH)
                    is AppLink.Target.OpenPrayerTimes -> navController.navigate(Routes.PRAYER_TIMES)
                    is AppLink.Target.OpenPrayerSetup -> {
                        // Going back from the setup lands on the times.
                        navController.navigate(Routes.PRAYER_TIMES)
                        navController.navigate(Routes.PRAYER_SETUP)
                    }
                    AppLink.Target.OpenUpdates -> navController.navigate(Routes.UPDATES)
                    null -> Unit
                }
            }
            SwipeDismissableNavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    HomeRoot(
                        onOpenSession = { navController.navigate(Routes.session(it)) },
                        onOpenTasbih = { navController.navigate(Routes.TASBIH) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    )
                }
                composable(Routes.SESSION) { entry ->
                    val session = entry.arguments?.getString(AdhkarNavArgs.SESSION) ?: Session.MORNING.name
                    SessionRoot(
                        onOpenDhikr = { index -> navController.navigate(Routes.counter(Session.valueOf(session), index)) },
                    )
                }
                composable(Routes.COUNTER) {
                    DhikrCounterRoot(onClose = { navController.popBackStack() })
                }
                composable(Routes.TASBIH) {
                    TasbihRoot(
                        onPickPhrase = { navController.navigate(Routes.TASBIH_PHRASE) },
                        onPickBuzz = { navController.navigate(Routes.TASBIH_BUZZ) },
                    )
                }
                composable(Routes.TASBIH_PHRASE) {
                    TasbihPhraseRoot(onDone = { navController.popBackStack() })
                }
                composable(Routes.TASBIH_BUZZ) {
                    TasbihBuzzRoot(onDone = { navController.popBackStack() })
                }
                composable(Routes.SETTINGS) {
                    SettingsRoot(
                        onOpenPinchSensitivity = { navController.navigate(Routes.PINCH_SENSITIVITY) },
                        onOpenReminders = { navController.navigate(Routes.REMINDERS) },
                        onOpenPrayerTimes = { navController.navigate(Routes.PRAYER_TIMES) },
                        onOpenPrayerSetup = { navController.navigate(Routes.PRAYER_SETUP) },
                        onOpenUpdates = { navController.navigate(Routes.UPDATES) },
                    )
                }
                composable(Routes.PRAYER_TIMES) {
                    PrayerTimesRoot(onOpenSetup = { navController.navigate(Routes.PRAYER_SETUP) })
                }
                composable(Routes.PRAYER_SETUP) {
                    PrayerSetupRoot(
                        onPickCity = { navController.navigate(Routes.PRAYER_COUNTRY) },
                        onPickMethod = { navController.navigate(Routes.PRAYER_METHOD) },
                    )
                }
                composable(Routes.PRAYER_METHOD) { entry ->
                    val setup = remember(entry) { navController.getBackStackEntry(Routes.PRAYER_SETUP) }
                    PrayerMethodRoot(
                        onDone = { navController.popBackStack() },
                        viewModel = koinViewModel(viewModelStoreOwner = setup),
                    )
                }
                composable(Routes.PRAYER_COUNTRY) {
                    CountryRoot(onPicked = { navController.navigate(Routes.prayerCity(it)) })
                }
                composable(Routes.PRAYER_CITY) {
                    CityRoot(onDone = { navController.popBackStack(Routes.PRAYER_SETUP, inclusive = false) })
                }
                composable(Routes.REMINDERS) {
                    RemindersRoot(
                        onPickTime = { navController.navigate(Routes.reminderTime(it)) },
                        onPickCount = { navController.navigate(Routes.REMINDER_COUNT) },
                    )
                }
                composable(Routes.REMINDER_TIME) {
                    ReminderTimeRoot(onDone = { navController.popBackStack() })
                }
                composable(Routes.REMINDER_COUNT) {
                    RandomCountRoot(onDone = { navController.popBackStack() })
                }
                composable(Routes.UPDATES) {
                    UpdateRoot()
                }
                composable(Routes.PINCH_SENSITIVITY) {
                    PinchSensitivityRoot()
                }
            }
        }
        AmbientCover()
    }
}

/** In ambient, every screen but a counting screen goes black, so nothing bright stays lit. */
@Composable
private fun AmbientCover() {
    val ambient = LocalAmbient.current ?: return
    if (ambient.isAmbient && !ambient.counting) {
        Box(Modifier.fillMaxSize().background(Color.Black))
    }
}
