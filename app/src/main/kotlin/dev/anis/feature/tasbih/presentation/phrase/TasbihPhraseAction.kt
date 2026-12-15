package dev.anis.feature.tasbih.presentation.phrase

sealed interface TasbihPhraseAction {
    data class OnPhraseClick(val id: Int) : TasbihPhraseAction
}
