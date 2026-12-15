package dev.anis.feature.adhkar.presentation.counter

import dev.anis.feature.adhkar.domain.Dhikr
import dev.anis.feature.adhkar.domain.SessionProgress

data class DhikrCounterState(
    val progress: SessionProgress,
    /** Index of the shown dhikr in [SessionProgress.adhkar]. */
    val index: Int = 0,
    /** True once every dhikr of the session is done. */
    val finished: Boolean = false,
) {
    val dhikr: Dhikr? get() = progress.adhkar.getOrNull(index)
    val count: Int get() = dhikr?.let(progress::countOf) ?: 0
    val total: Int get() = progress.adhkar.size
}
