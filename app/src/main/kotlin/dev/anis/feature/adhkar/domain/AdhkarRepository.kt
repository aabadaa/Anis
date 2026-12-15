package dev.anis.feature.adhkar.domain

/** The bundled adhkar text. */
interface AdhkarRepository {
    /** The session's adhkar, ordered by id. */
    suspend fun forSession(session: Session): List<Dhikr>
}
