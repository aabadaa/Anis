package dev.anis.feature.adhkar.data

import dev.anis.feature.adhkar.domain.Dhikr
import dev.anis.feature.adhkar.domain.Period
import kotlinx.serialization.Serializable

/** One entry of assets/adhkar.json (built by scripts/build_adhkar_asset.py). */
@Serializable
data class DhikrDto(
    val id: Int,
    val text: String,
    val count: Int,
    val period: String,
    val virtue: String = "",
    val translation: String = "",
)

/** Null for an entry whose period this version does not know. */
fun DhikrDto.toDhikr(): Dhikr? {
    val period = Period.entries.firstOrNull { it.name == period } ?: return null
    return Dhikr(id, text, count, period, virtue, translation)
}
