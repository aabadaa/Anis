package dev.anis.feature.prayertimes.data

import android.content.Context
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.CityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId

/** Reads assets/cities.tsv (see scripts/build_cities_asset.py) once and keeps it while the app is open. */
class AssetCityRepository(private val context: Context) : CityRepository {

    @Volatile
    private var cache: List<City>? = null

    override suspend fun all(): List<City> = cache ?: withContext(Dispatchers.IO) {
        context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).useLines(::parseCities).also { cache = it }
    }

    private companion object {
        const val ASSET = "cities.tsv"
    }
}

/** The first line holds the time zones; each other line is a city that points to one of them. */
internal fun parseCities(lines: Sequence<String>): List<City> {
    val iterator = lines.iterator()
    val zones = iterator.next().split('\t').map(ZoneId::of)
    return iterator.asSequence().filter { it.isNotEmpty() }.map { line ->
        val (country, name, arabicName, latitude, longitude) = line.split('\t')
        City(
            name = name,
            arabicName = arabicName.ifEmpty { null },
            country = country,
            latitude = latitude.toDouble(),
            longitude = longitude.toDouble(),
            zone = zones[line.substringAfterLast('\t').toInt()],
        )
    }.toList()
}
