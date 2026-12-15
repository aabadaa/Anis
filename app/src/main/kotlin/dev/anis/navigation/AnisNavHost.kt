package dev.anis.navigation

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import dev.anis.core.presentation.theme.AnisTheme
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.AdhkarNavArgs
import dev.anis.feature.adhkar.presentation.counter.DhikrCounterRoot
import dev.anis.feature.adhkar.presentation.session.SessionRoot
import dev.anis.feature.home.presentation.HomeRoot
import dev.anis.feature.settings.presentation.SettingsRoot
import dev.anis.feature.settings.presentation.sensitivity.PinchSensitivityRoot
import dev.anis.feature.tasbih.presentation.buzz.TasbihBuzzRoot
import dev.anis.feature.tasbih.presentation.counter.TasbihRoot
import dev.anis.feature.tasbih.presentation.phrase.TasbihPhraseRoot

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

    fun session(session: Session) = "session/${session.name}"
    fun counter(session: Session, index: Int) = "counter/${session.name}/$index"
}

@Composable
fun AnisApp() {
    AnisTheme {
        AppScaffold {
            val navController = rememberSwipeDismissableNavController()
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
                    SettingsRoot(onOpenPinchSensitivity = { navController.navigate(Routes.PINCH_SENSITIVITY) })
                }
                composable(Routes.PINCH_SENSITIVITY) {
                    PinchSensitivityRoot()
                }
            }
        }
    }
}
