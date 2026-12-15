package dev.anis.feature.tasbih.presentation.counter

sealed interface TasbihAction {
    data object OnCount : TasbihAction
    data object OnUndo : TasbihAction
    data object OnResetConfirmed : TasbihAction

    /** Open the dhikr picker. Handled by the Root as navigation. */
    data object OnPhraseClick : TasbihAction

    /** Open the buzz picker. Handled by the Root as navigation. */
    data object OnBuzzClick : TasbihAction
}
