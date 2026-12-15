package dev.anis.feature.adhkar.data

import android.content.Context
import dev.anis.feature.adhkar.domain.AdhkarRepository
import dev.anis.feature.adhkar.domain.Dhikr
import dev.anis.feature.adhkar.domain.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Reads the bundled adhkar (assets/adhkar.json) once and keeps them in memory. */
class AssetAdhkarRepository(private val context: Context) : AdhkarRepository {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cache: List<Dhikr>? = null

    private suspend fun all(): List<Dhikr> = cache ?: withContext(Dispatchers.IO) {
        context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).use { reader ->
            json.decodeFromString<List<DhikrDto>>(reader.readText())
        }.mapNotNull { it.toDhikr() }.sortedBy { it.id }.also { cache = it }
    }

    override suspend fun forSession(session: Session): List<Dhikr> = all().filter(session::includes)

    private companion object {
        const val ASSET = "adhkar.json"
    }
}
