package dev.anis.feature.prayertimes.domain

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The nearest of these cities to a position, for its name, country and time zone. The position
 * itself is kept, because the times are calculated for it.
 */
fun List<City>.nearestTo(latitude: Double, longitude: Double): City? =
    minByOrNull { angleBetween(it.latitude, it.longitude, latitude, longitude) }
        ?.copy(latitude = latitude, longitude = longitude)

/** The haversine angle between two points on the globe, in radians. */
private fun angleBetween(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val a1 = Math.toRadians(lat1)
    val a2 = Math.toRadians(lat2)
    val h = sin((a2 - a1) / 2).pow(2) + cos(a1) * cos(a2) * sin(Math.toRadians(lon2 - lon1) / 2).pow(2)
    return 2 * asin(sqrt(h.coerceIn(0.0, 1.0)))
}
