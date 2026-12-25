package dev.anis.feature.updates.data

import dev.anis.core.domain.AppLanguage
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.VersionNotes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Reads the latest release from GitHub. Drafts and pre-releases are never the latest. */
class GitHubReleases {

    /** Null when the latest release has no APK. */
    suspend fun latest(): AppRelease? = parseRelease(read(LATEST_URL))

    /** The short notes of every version up to [version], as kept in the repository at its tag. */
    suspend fun notes(version: AppVersion, language: AppLanguage): List<VersionNotes> =
        parseNotes(read("$RAW_URL/v${version.name}/whats-new.json"), language)

    private suspend fun read(url: String): String = withContext(Dispatchers.IO) {
        val connection = openGitHub(url)
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("GitHub answered ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val LATEST_URL = "https://api.github.com/repos/aabadaa/Anis/releases/latest"
        const val RAW_URL = "https://raw.githubusercontent.com/aabadaa/Anis"
    }
}

/** GitHub refuses requests without a User-Agent. */
internal fun openGitHub(url: String): HttpURLConnection =
    (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 20_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "Anis")
    }

private val json = Json { ignoreUnknownKeys = true }

internal fun parseRelease(body: String): AppRelease? {
    val release = try {
        json.decodeFromString<ReleaseDto>(body)
    } catch (e: SerializationException) {
        throw IOException("Unexpected answer from GitHub", e)
    }
    val apk = release.assets.firstOrNull { it.name.endsWith(".apk") } ?: return null
    return AppRelease(
        version = AppVersion.ofTag(release.tag),
        apkUrl = apk.url,
        apkBytes = apk.size,
        sha256 = apk.digest?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:"),
    )
}

internal fun parseNotes(body: String, language: AppLanguage): List<VersionNotes> {
    val notes = try {
        json.decodeFromString<Map<String, NotesDto>>(body)
    } catch (e: SerializationException) {
        throw IOException("Unexpected notes from GitHub", e)
    }
    return notes.map { (version, lines) ->
        VersionNotes(AppVersion(version), if (language == AppLanguage.ARABIC) lines.ar else lines.en)
    }
}

@Serializable
private data class NotesDto(val ar: List<String>, val en: List<String>)

@Serializable
private data class ReleaseDto(
    @SerialName("tag_name") val tag: String,
    val assets: List<AssetDto> = emptyList(),
)

@Serializable
private data class AssetDto(
    val name: String,
    val size: Long,
    @SerialName("browser_download_url") val url: String,
    val digest: String? = null,
)
