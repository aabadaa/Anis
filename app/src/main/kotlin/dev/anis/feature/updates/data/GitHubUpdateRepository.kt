package dev.anis.feature.updates.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.anis.core.domain.LanguageRepository
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.UpdateRepository
import dev.anis.feature.updates.domain.VersionNotes
import dev.anis.feature.updates.domain.between
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class GitHubUpdateRepository(
    context: Context,
    private val store: DataStore<Preferences>,
    private val releases: GitHubReleases,
    private val languages: LanguageRepository,
) : UpdateRepository {

    override val installed = AppVersion(
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty(),
    )

    // Compared again on each read, so the row clears itself once the update is installed.
    override val newer: Flow<AppVersion?> = store.data.map { prefs ->
        prefs[LATEST]?.let(::AppVersion)?.takeIf { it > installed }
    }

    override suspend fun check(): AppRelease? {
        val latest = releases.latest() ?: return null
        store.edit { it[LATEST] = latest.version.name }
        return latest.takeIf { it.version > installed }
    }

    override suspend fun whatsNew(release: AppRelease): List<VersionNotes> = try {
        releases.notes(release.version, languages.language).between(installed, release.version)
    } catch (_: IOException) {
        emptyList()
    }

    override suspend fun markAnnounced(version: AppVersion): Boolean {
        var first = false
        store.edit { prefs ->
            first = prefs[ANNOUNCED] != version.name
            prefs[ANNOUNCED] = version.name
        }
        return first
    }

    private companion object {
        val LATEST = stringPreferencesKey("update_latest")
        val ANNOUNCED = stringPreferencesKey("update_announced")
    }
}
