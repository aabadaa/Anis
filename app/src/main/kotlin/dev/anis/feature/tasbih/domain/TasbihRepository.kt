package dev.anis.feature.tasbih.domain

import kotlinx.coroutines.flow.Flow

interface TasbihRepository {
    val state: Flow<TasbihState>

    /** Adds [change] (1 or -1) to the selected dhikr's count and the running total, never below zero. */
    suspend fun change(change: Int)

    /** Sets the selected dhikr's count back to zero. The running total stays. */
    suspend fun reset()

    suspend fun selectPhrase(id: Int)

    /** Sets how often the selected dhikr buzzes. 0 turns the round buzz off. */
    suspend fun setTarget(target: Int)
}
