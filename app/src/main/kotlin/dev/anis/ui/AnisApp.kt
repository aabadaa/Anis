package dev.anis.ui

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import dev.anis.AdhkarViewModel
import dev.anis.data.Session

private object Routes {
    const val HOME = "home"
    const val SESSION = "session/{session}"
    const val COUNTER = "counter/{session}/{index}"
    const val TASBIH = "tasbih"
    const val TASBIH_PHRASE = "tasbih/phrase"
    const val TASBIH_BUZZ = "tasbih/buzz"
    const val SETTINGS = "settings"

    fun session(session: Session) = "session/${session.name}"
    fun counter(session: Session, index: Int) = "counter/${session.name}/$index"
}

@Composable
fun AnisApp(viewModel: AdhkarViewModel) {
    MaterialTheme {
        AppScaffold {
            val navController = rememberSwipeDismissableNavController()
            SwipeDismissableNavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        onOpenSession = { navController.navigate(Routes.session(it)) },
                        onOpenTasbih = { navController.navigate(Routes.TASBIH) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    )
                }
                composable(Routes.SESSION) { entry ->
                    val session = Session.valueOf(entry.arguments?.getString("session") ?: Session.MORNING.name)
                    SessionScreen(
                        viewModel = viewModel,
                        session = session,
                        onOpenDhikr = { index -> navController.navigate(Routes.counter(session, index)) },
                    )
                }
                composable(Routes.COUNTER) { entry ->
                    val session = Session.valueOf(entry.arguments?.getString("session") ?: Session.MORNING.name)
                    val index = entry.arguments?.getString("index")?.toIntOrNull() ?: 0
                    DhikrCounterScreen(
                        viewModel = viewModel,
                        session = session,
                        startIndex = index,
                        onClose = { navController.popBackStack() },
                    )
                }
                composable(Routes.TASBIH) {
                    TasbihScreen(
                        viewModel = viewModel,
                        onPickPhrase = { navController.navigate(Routes.TASBIH_PHRASE) },
                        onPickBuzz = { navController.navigate(Routes.TASBIH_BUZZ) },
                    )
                }
                composable(Routes.TASBIH_PHRASE) {
                    TasbihPhraseScreen(viewModel = viewModel, onDone = { navController.popBackStack() })
                }
                composable(Routes.TASBIH_BUZZ) {
                    TasbihBuzzScreen(viewModel = viewModel, onDone = { navController.popBackStack() })
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}

internal fun Session.titleRes(): Int = when (this) {
    Session.MORNING -> dev.anis.R.string.morning
    Session.EVENING -> dev.anis.R.string.evening
}
