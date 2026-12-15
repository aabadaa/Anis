package dev.anis.feature.adhkar.domain

/** One session's adhkar with today's counts. */
data class SessionProgress(
    val session: Session,
    val adhkar: List<Dhikr> = emptyList(),
    val counts: Map<Int, Int> = emptyMap(),
) {
    val loaded: Boolean get() = adhkar.isNotEmpty()

    /** True once anything was counted today. */
    val started: Boolean get() = counts.values.any { it > 0 }

    fun countOf(dhikr: Dhikr): Int = counts[dhikr.id] ?: 0

    fun isDone(dhikr: Dhikr): Boolean = countOf(dhikr) >= dhikr.count

    val doneCount: Int get() = adhkar.count(::isDone)

    val isComplete: Boolean get() = loaded && doneCount == adhkar.size

    /** The first dhikr not yet finished, or 0 when all are done. */
    val firstOpenIndex: Int get() = adhkar.indexOfFirst { !isDone(it) }.coerceAtLeast(0)
}
