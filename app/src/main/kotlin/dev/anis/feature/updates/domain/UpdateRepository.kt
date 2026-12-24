package dev.anis.feature.updates.domain

import kotlinx.coroutines.flow.Flow

interface UpdateRepository {
    val installed: AppVersion

    /** The newest version found by the last check, or null when Anis is up to date. */
    val newer: Flow<AppVersion?>

    /** Asks for the latest release. Null when Anis is up to date; throws IOException when it cannot ask. */
    suspend fun check(): AppRelease?

    /** Remembers that [version] was announced. True the first time only, so each version is announced once. */
    suspend fun markAnnounced(version: AppVersion): Boolean
}
