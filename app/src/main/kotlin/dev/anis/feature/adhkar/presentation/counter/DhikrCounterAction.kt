package dev.anis.feature.adhkar.presentation.counter

sealed interface DhikrCounterAction {
    data object OnCount : DhikrCounterAction
    data object OnUndo : DhikrCounterAction

    /** Back on the closing screen. Handled by the Root as navigation. */
    data object OnCloseClick : DhikrCounterAction
}
