package dev.anis.feature.home.presentation

import dev.anis.feature.adhkar.domain.Session

/** All home actions are navigation, handled by the Root. */
sealed interface HomeAction {
    data class OnSessionClick(val session: Session) : HomeAction
    data object OnTasbihClick : HomeAction
    data object OnSettingsClick : HomeAction
}
