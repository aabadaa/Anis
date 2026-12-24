package dev.anis.feature.prayertimes.widget

import android.app.PendingIntent
import android.content.Intent
import androidx.concurrent.futures.SuspendToFutureAdapter
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders.TimeInterval
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture
import dev.anis.MainActivity
import dev.anis.R
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.core.domain.LanguageRepository
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.navigation.AppLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.Instant

/**
 * The prayer times one swipe from the watch face. Like the complications, each request is worked
 * out from the saved city and holds the next two days, one timeline entry per prayer.
 */
class PrayerTileService : TileService(), KoinComponent {

    private val repository: PrayerSettingsRepository by inject()
    private val languages: LanguageRepository by inject()
    private val schedule: PrayerSchedule by inject()
    private val widgets: SystemPrayerWidgets by inject()

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<Tile> =
        SuspendToFutureAdapter.launchFuture(Dispatchers.Default) { tile(requestParams) }

    private suspend fun tile(request: RequestBuilders.TileRequest): Tile {
        val settings = repository.settings.first()
        widgets.setNextAlarm(settings)
        val now = Instant.now()
        val layout = PrayerTileLayout(
            context = SystemLanguageRepository.inAppLanguage(this),
            language = languages.language,
            screen = request.deviceConfiguration,
        )
        val timeline = Timeline.Builder()
        val city = settings.city
        val slots = schedule.slots(now, settings)
        if (city == null || slots.isEmpty()) {
            val tap = request.tap(AppLink.prayerSetup(this), REQUEST_SETUP)
            timeline.addTimelineEntry(entry(layout.message(R.string.prayer_no_city, tap)))
        } else {
            val tap = request.tap(AppLink.prayerTimes(this), REQUEST_TIMES)
            slots.forEach { slot ->
                timeline.addTimelineEntry(entry(layout.prayers(slot.moment, city, now, tap), slot.start, slot.end))
            }
            // Should every refresh fail for two days, say so rather than show an old prayer.
            timeline.addTimelineEntry(entry(layout.message(R.string.prayer_widget_open, tap), slots.last().end))
        }
        return Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setFreshnessIntervalMillis(FRESH_FOR_MILLIS)
            .setTileTimeline(timeline.build())
            .build()
    }

    private fun entry(
        root: androidx.wear.protolayout.LayoutElementBuilders.LayoutElement,
        from: Instant? = null,
        until: Instant? = null,
    ): TimelineEntry {
        val entry = TimelineEntry.Builder().setLayout(Layout.Builder().setRoot(root).build())
        if (from != null) {
            val validity = TimeInterval.Builder().setStartMillis(from.toEpochMilli())
            validity.setEndMillis(until?.toEpochMilli() ?: Long.MAX_VALUE)
            entry.setValidity(validity.build())
        }
        return entry.build()
    }

    /** Newer tiles can send the same link as the watch face; older ones start the activity by name. */
    private fun RequestBuilders.TileRequest.tap(link: Intent, request: Int): Clickable = scope.clickable(
        pendingIntent = PendingIntent.getActivity(
            this@PrayerTileService,
            request,
            link,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        ),
        id = "open",
        fallbackAction = ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(packageName)
                    .setClassName(MainActivity::class.java.name)
                    .apply {
                        link.extras?.let { extras ->
                            extras.keySet().forEach { key ->
                                addKeyToExtraMapping(key, ActionBuilders.stringExtra(extras.getString(key).orEmpty()))
                            }
                        }
                    }
                    .build(),
            )
            .build(),
    )

    /** The tile has no images. */
    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest,
    ): ListenableFuture<ResourceBuilders.Resources> = SuspendToFutureAdapter.launchFuture {
        ResourceBuilders.Resources.Builder().setVersion(RESOURCES_VERSION).build()
    }

    private companion object {
        const val RESOURCES_VERSION = "1"
        const val FRESH_FOR_MILLIS = 4 * 60 * 60 * 1_000L
        const val REQUEST_TIMES = 210
        const val REQUEST_SETUP = 211
    }
}
