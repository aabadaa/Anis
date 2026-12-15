package dev.anis.feature.tasbih.domain

/**
 * The free tasbih. Each dhikr keeps its own count and its own buzz interval;
 * [count] and [target] are those of the selected [phraseId].
 */
data class TasbihState(
    val phraseId: Int = 0,
    val counts: Map<Int, Int> = emptyMap(),
    val targets: Map<Int, Int> = emptyMap(),
    val total: Int = 0,
) {
    val phrase: TasbihPhrase get() = TasbihPhrases.byId(phraseId)
    val count: Int get() = countOf(phraseId)
    val target: Int get() = targetOf(phraseId)

    fun countOf(id: Int): Int = counts[id] ?: 0

    /** The buzz interval chosen for dhikr [id], or its default. 0 means no round buzz. */
    fun targetOf(id: Int): Int = targets[id] ?: TasbihPhrases.byId(id).defaultTarget
}
