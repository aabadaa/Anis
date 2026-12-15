package dev.anis.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Reads the bundled adhkar (assets/adhkar.json, built by scripts/build_adhkar_asset.py). */
class AdhkarRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cache: List<Dhikr>? = null

    suspend fun all(): List<Dhikr> = cache ?: withContext(Dispatchers.IO) {
        context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).use { reader ->
            json.decodeFromString<List<Dhikr>>(reader.readText())
        }.sortedBy { it.id }.also { cache = it }
    }

    suspend fun forSession(session: Session): List<Dhikr> = all().filter(session::includes)

    private companion object {
        const val ASSET = "adhkar.json"
    }
}
