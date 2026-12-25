package dev.anis.feature.updates.domain

import kotlinx.coroutines.flow.Flow

interface UpdateRepository {
    val installed: AppVersion

    /** The newest version found by the last check, or null when Anis is up to date. */
    val newer: Flow<AppVersion?>

    /** Asks for the latest release. Null when Anis is up to date; throws IOException when it cannot ask. */
    suspend fun check(): AppRelease?

    /**
     * What is new after the installed version, up to and including [release], newest first.
     * Empty when it cannot be read; the update works without it.
     */
    suspend fun whatsNew(release: AppRelease): List<VersionNotes>

    /** Remembers that [version] was announced. True the first time only, so each version is announced once. */
    suspend fun markAnnounced(version: AppVersion): Boolean
}
