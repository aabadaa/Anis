package dev.anis.feature.adhkar.presentation.session

sealed interface SessionAction {
    /** Open the counter at [index]. Handled by the Root as navigation. */
    data class OnDhikrClick(val index: Int) : SessionAction

    /** Start or Continue: open the counter at the first unfinished dhikr. Handled by the Root. */
    data object OnContinueClick : SessionAction

    data object OnStartOverConfirmed : SessionAction
}
