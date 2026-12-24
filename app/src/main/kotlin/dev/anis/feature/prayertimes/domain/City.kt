package dev.anis.feature.prayertimes.domain

import dev.anis.core.domain.AppLanguage
import java.time.ZoneId

/** A place to calculate prayer times for. [country] is its ISO 3166 code, such as "SY". */
data class City(
    val name: String,
    /** Null when the source has no Arabic name; [name] is shown then. */
    val arabicName: String?,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val zone: ZoneId,
) {
    fun nameIn(language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) arabicName ?: name else name
}
