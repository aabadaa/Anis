package dev.anis.feature.tasbih.presentation.buzz

sealed interface TasbihBuzzAction {
    /** [target] 0 turns the round buzz off. */
    data class OnChoiceClick(val target: Int) : TasbihBuzzAction
}
