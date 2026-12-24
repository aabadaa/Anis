package dev.anis.feature.prayertimes.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerWidgets
import kotlinx.coroutines.flow.first
import java.time.Instant

/**
 * Keeps the complications and the tile right without the app being opened. What they show is
 * always worked out from the saved city when the system asks, and already covers two days. On top
 * of the system's own periodic requests, an alarm at every prayer asks for fresh content, and
 * each of these routes sets the next alarm, so losing one is mended by another.
 */
class SystemPrayerWidgets(
    private val context: Context,
    private val repository: PrayerSettingsRepository,
    private val schedule: PrayerSchedule,
) : PrayerWidgets {

    private val alarms = context.getSystemService(AlarmManager::class.java)

    override suspend fun refresh() {
        setNextAlarm(repository.settings.first())
        COMPLICATIONS.forEach { service ->
            ComplicationDataSourceUpdateRequester.create(context, ComponentName(context, service)).requestUpdateAll()
        }
        TileService.getUpdater(context).requestUpdate(PrayerTileService::class.java)
    }

    /** At the next prayer, or none without a city. Setting it again only replaces it. */
    fun setNextAlarm(settings: PrayerSettings) {
        val pending = refreshIntent(REQUEST_NEXT_PRAYER)
        val next = schedule.momentAt(Instant.now(), settings)?.next
        if (next == null) {
            alarms.cancel(pending)
            return
        }
        // A second late, so the next prayer is already the one after.
        wakeAt(next.at.toEpochMilli() + 1_000, pending)
    }

    /**
     * Once more in a minute, for a watch that has just started: its watch face is still being set up
     * then, and now and then a slot misses the first refresh and keeps what it had before.
     */
    fun refreshAgainSoon() = wakeAt(System.currentTimeMillis() + 60_000, refreshIntent(REQUEST_AFTER_START))

    private fun refreshIntent(request: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        request,
        PrayerTimesReceiver.refreshIntent(context),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun wakeAt(at: Long, pending: PendingIntent) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }

    private companion object {
        const val REQUEST_NEXT_PRAYER = 0
        const val REQUEST_AFTER_START = 1
        val COMPLICATIONS = listOf(
            TimeLeftComplicationService::class.java,
            TimeLeftGaugeComplicationService::class.java,
            PrayerTimeComplicationService::class.java,
            SunTimesComplicationService::class.java,
            TodayComplicationService::class.java,
            TodayPictureComplicationService::class.java,
        )
    }
}
