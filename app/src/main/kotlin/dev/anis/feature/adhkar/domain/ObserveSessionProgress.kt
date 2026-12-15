package dev.anis.feature.adhkar.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow

/** A session's adhkar joined with today's counts. Shared by the home, session and counter screens. */
class ObserveSessionProgress(
    private val adhkar: AdhkarRepository,
    private val progress: SessionProgressRepository,
) {
    operator fun invoke(session: Session): Flow<SessionProgress> =
        combine(flow { emit(adhkar.forSession(session)) }, progress.counts(session)) { list, counts ->
            SessionProgress(session, list, counts)
        }
}
