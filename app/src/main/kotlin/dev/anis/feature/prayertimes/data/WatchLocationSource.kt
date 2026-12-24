package dev.anis.feature.prayertimes.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import dev.anis.feature.prayertimes.domain.LocationResult
import dev.anis.feature.prayertimes.domain.LocationSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * One position from the platform's location service, no Google Play services needed. The caller
 * makes sure ACCESS_COARSE_LOCATION is granted; without it the answer is [LocationResult.NotFound].
 */
class WatchLocationSource(private val context: Context) : LocationSource {

    private val manager = context.getSystemService(LocationManager::class.java)

    override suspend fun locate(): LocationResult {
        if (!manager.isLocationEnabled) return LocationResult.TurnedOff
        val location = try {
            withTimeoutOrNull(TIMEOUT_MILLIS) { providers().firstNotNullOfOrNull { fix(it) } }
        } catch (_: SecurityException) {
            null
        }
        return location?.let { LocationResult.Found(it.latitude, it.longitude) } ?: LocationResult.NotFound
    }

    private fun providers(): List<String> {
        val best = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            // A coarse permission opens GPS only from Android 12.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.GPS_PROVIDER)
        }
        return best.filter { it in manager.allProviders && manager.isProviderEnabled(it) }
    }

    @SuppressLint("MissingPermission") // Asked for by the screen; a refusal is caught in locate().
    private suspend fun fix(provider: String): Location? = suspendCancellableCoroutine { continuation ->
        val cancel = CancellationSignal()
        continuation.invokeOnCancellation { cancel.cancel() }
        manager.getCurrentLocation(provider, cancel, context.mainExecutor) { location ->
            if (continuation.isActive) continuation.resume(location)
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 45_000L
    }
}
