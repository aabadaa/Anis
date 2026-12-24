package dev.anis.feature.updates.domain

import kotlinx.coroutines.flow.Flow

interface UpdateInstaller {
    /** Emits when the system refuses an update or the person cancels it. A finished update closes Anis instead. */
    val failures: Flow<Unit>

    /** Whether the person has allowed Anis to install apps. */
    fun isAllowed(): Boolean

    /**
     * Downloads [release], reporting progress from 0 to 1, and hands it to the system to install.
     * Throws IOException when the download fails or does not match the release.
     */
    suspend fun install(release: AppRelease, onProgress: (Float) -> Unit)
}
