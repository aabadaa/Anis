package dev.anis.feature.adhkar.domain

import kotlinx.coroutines.flow.Flow

/** Today's count of each dhikr in a session. Counts start again from zero on a new calendar day. */
interface SessionProgressRepository {

    fun counts(session: Session): Flow<Map<Int, Int>>

    /** Applies [change] to the count of dhikr [id], keeping it within 0..[target], and returns the new count. */
    suspend fun updateCount(session: Session, id: Int, target: Int, change: Int): Int

    suspend fun reset(session: Session)
}
