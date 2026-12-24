package dev.anis.feature.prayertimes.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationText
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.CountDownTimeReference
import androidx.wear.watchface.complications.data.GoalProgressComplicationData
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.MonochromaticImageComplicationData
import androidx.wear.watchface.complications.data.PhotoImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.data.TimeDifferenceComplicationText
import androidx.wear.watchface.complications.data.TimeDifferenceStyle
import androidx.wear.watchface.complications.datasource.ComplicationDataTimeline
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingTimelineComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.TimeInterval
import androidx.wear.watchface.complications.datasource.TimelineEntry
import dev.anis.R
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.core.domain.LanguageRepository
import dev.anis.feature.prayertimes.domain.PrayerMoment
import dev.anis.feature.prayertimes.domain.PrayerSchedule
import dev.anis.feature.prayertimes.domain.PrayerSettingsRepository
import dev.anis.feature.prayertimes.domain.PrayerSlot
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.domain.PrayerTime
import dev.anis.feature.prayertimes.presentation.iconRes
import dev.anis.navigation.AppLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit

/**
 * Gives the watch face the next two days at once, worked out from the saved city on every
 * request. The watch face moves to the next prayer and ticks the countdown by itself.
 */
abstract class PrayerComplicationService : SuspendingTimelineComplicationDataSourceService(), KoinComponent {

    private val repository: PrayerSettingsRepository by inject()
    private val schedule: PrayerSchedule by inject()
    private val widgets: SystemPrayerWidgets by inject()
    private val languages: LanguageRepository by inject()

    /** The times this source is about; the others do not exist for it. */
    protected open val stops: Set<PrayerStop> = PrayerStop.entries.toSet()

    /** A gauge stands still within an entry, so its prayers get several. */
    protected open val pieces: Int = 1

    /** Whether this source's pictures are for a wide slot, not a round one. */
    protected open val wide: Boolean = false

    /** Null for a type this source does not offer. */
    protected abstract fun build(type: ComplicationType, content: Content): ComplicationData?

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationDataTimeline? =
        withContext(Dispatchers.Default) {
            val settings = repository.settings.first()
            widgets.setNextAlarm(settings)
            val context = SystemLanguageRepository.inAppLanguage(this@PrayerComplicationService)
            val pictures = PrayerPictures(context, languages.language)
            val type = request.complicationType
            val slots = schedule.slots(Instant.now(), settings, pieces = pieces, stops = stops)
            val zone = settings.city?.zone
            if (zone == null || slots.isEmpty()) {
                return@withContext chooseCity(context, pictures, type)?.let { ComplicationDataTimeline(it, emptyList()) }
            }
            val tap = open(AppLink.prayerTimes(this@PrayerComplicationService), REQUEST_TIMES)
            fun dataOf(slot: PrayerSlot) = build(
                type,
                Content(context, pictures, slot.moment, zone, slot.progress, tap) { countdown(slot.moment.next.at, it) },
            )
            val entries = slots.mapNotNull { slot ->
                dataOf(slot)?.let { TimelineEntry(TimeInterval(slot.start, slot.end), it) }
            }
            // Built anew, never the first entry's own object: the library puts the timeline inside the
            // default, so a shared object would hold itself and overflow the stack when sent.
            val current = dataOf(slots.first()) ?: return@withContext null
            val runOut = runOut(context, pictures, type) ?: return@withContext null
            // Should every refresh fail for two days, say so rather than show an old prayer. It is
            // an entry, not the default, because old watch faces know no timeline and only ever
            // show the default: for them that is the current prayer, renewed by the alarm.
            val afterLast = TimeInterval(slots.last().end, slots.last().end.plus(Duration.ofDays(3_650)))
            ComplicationDataTimeline(current, entries + TimelineEntry(afterLast, runOut))
        }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val context = SystemLanguageRepository.inAppLanguage(this)
        val day = SAMPLE_DAY.filter { it.stop in stops }
        val next = day.first { it.stop == PrayerStop.DHUHR || it.stop == PrayerStop.MAGHRIB }
        val moment = PrayerMoment(previous = day.first(), next = next, day = day)
        val pictures = PrayerPictures(context, languages.language)
        return build(
            type,
            Content(context, pictures, moment, ZoneOffset.UTC, 0.3f, tap = null) { it.replace("^1", "3:28").asText() },
        )
    }

    /**
     * Ticks in the watch face with no work here: "3:28", then "0:05". This style formats with
     * Western digits whatever the watch's language.
     */
    private fun countdown(to: Instant, template: String): ComplicationText =
        TimeDifferenceComplicationText.Builder(TimeDifferenceStyle.STOPWATCH, CountDownTimeReference(to))
            .setMinimumTimeUnit(TimeUnit.MINUTES)
            .setDisplayAsNow(false)
            .setText(template)
            .build()

    /** One prayer's worth of a widget, and the forms it can take. */
    protected class Content(
        val context: Context,
        val pictures: PrayerPictures,
        val moment: PrayerMoment,
        val zone: ZoneId,
        private val progress: Float,
        private val tap: PendingIntent?,
        /** Text with the ticking time left in place of "^1". */
        val timeLeft: (template: String) -> ComplicationText,
    ) {
        val name: String = context.nameOf(moment.next.stop)
        val clock: String = moment.next.clockText(zone)

        private val spoken: ComplicationText get() = timeLeft("$name $clock, ${context.getString(R.string.prayer_in)}")
        private val icon get() = MonochromaticImage.Builder(Icon.createWithResource(context.packageName, moment.next.stop.iconRes)).build()

        // No icon: watch faces that see one tend to show it instead of the prayer's name.
        fun shortText(text: ComplicationText) = ShortTextComplicationData.Builder(text, spoken)
            .setTitle(name.asText())
            .setTapAction(tap)
            .build()

        fun longText(text: ComplicationText, title: String?, description: ComplicationText = spoken) =
            LongTextComplicationData.Builder(text, description)
                .setTitle(title?.asText())
                .setMonochromaticImage(icon)
                .setTapAction(tap)
                .build()

        /** With the prayer's own icon, as a gauge along the edge has room for that but not for the name. */
        fun rangedValue(text: ComplicationText) = RangedValueComplicationData.Builder(progress, 0f, 1f, spoken)
            .setTitle(name.asText())
            .setText(text)
            .setMonochromaticImage(icon)
            .setTapAction(tap)
            .build()

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        fun goalProgress(text: ComplicationText) = GoalProgressComplicationData.Builder(progress, 1f, spoken)
            .setTitle(name.asText())
            .setText(text)
            .setMonochromaticImage(icon)
            .setTapAction(tap)
            .build()

        fun monochromaticImage() = MonochromaticImageComplicationData.Builder(icon, spoken).setTapAction(tap).build()

        fun smallImage(image: Icon, description: ComplicationText = spoken) =
            SmallImageComplicationData.Builder(SmallImage.Builder(image, SmallImageType.PHOTO).build(), description)
                .setTapAction(tap)
                .build()

        fun photoImage(image: Icon, description: ComplicationText) =
            PhotoImageComplicationData.Builder(image, description).setTapAction(tap).build()
    }

    private fun chooseCity(context: Context, pictures: PrayerPictures, type: ComplicationType) = message(
        pictures = pictures,
        type = type,
        title = context.getString(R.string.prayer_widget_choose),
        short = context.getString(R.string.prayer_widget_city),
        long = context.getString(R.string.prayer_no_city),
        tap = open(AppLink.prayerSetup(this), REQUEST_SETUP),
    )

    private fun runOut(context: Context, pictures: PrayerPictures, type: ComplicationType) = message(
        pictures = pictures,
        type = type,
        title = context.getString(R.string.app_name),
        short = "—",
        long = context.getString(R.string.prayer_widget_open),
        tap = open(AppLink.prayerTimes(this), REQUEST_TIMES),
    )

    private fun message(
        pictures: PrayerPictures,
        type: ComplicationType,
        title: String,
        short: String,
        long: String,
        tap: PendingIntent,
    ): ComplicationData? {
        val words = long.asText()
        val icon = MonochromaticImage.Builder(Icon.createWithResource(this, R.drawable.ic_prayer)).build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && type == ComplicationType.GOAL_PROGRESS) {
            return GoalProgressComplicationData.Builder(0f, 1f, words)
                .setTitle(title.asText()).setText(short.asText()).setMonochromaticImage(icon).setTapAction(tap).build()
        }
        return when (type) {
            ComplicationType.SHORT_TEXT ->
                ShortTextComplicationData.Builder(short.asText(), words).setTitle(title.asText()).setTapAction(tap).build()
            ComplicationType.LONG_TEXT ->
                LongTextComplicationData.Builder(words, words).setMonochromaticImage(icon).setTapAction(tap).build()
            ComplicationType.RANGED_VALUE -> RangedValueComplicationData.Builder(0f, 0f, 1f, words)
                .setTitle(title.asText()).setText(short.asText()).setMonochromaticImage(icon).setTapAction(tap).build()
            ComplicationType.MONOCHROMATIC_IMAGE ->
                MonochromaticImageComplicationData.Builder(icon, words).setTapAction(tap).build()
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                SmallImage.Builder(pictures.message(long, wide), SmallImageType.PHOTO).build(),
                words,
            ).setTapAction(tap).build()
            ComplicationType.PHOTO_IMAGE ->
                PhotoImageComplicationData.Builder(pictures.message(long, wide), words).setTapAction(tap).build()
            else -> null
        }
    }

    private fun open(intent: Intent, request: Int): PendingIntent =
        PendingIntent.getActivity(this, request, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private companion object {
        const val REQUEST_TIMES = 200
        const val REQUEST_SETUP = 201

        /** For the previews in the list of widgets, where no city may be set yet. */
        val SAMPLE_DAY = listOf("06:07", "07:36", "12:35", "15:14", "17:32", "18:56").zip(PrayerStop.entries) { clock, stop ->
            val date = LocalDate.of(2026, 12, 24)
            PrayerTime(stop, date, date.atTime(LocalTime.parse(clock)).toInstant(ZoneOffset.UTC))
        }
    }
}

internal fun String.asText(): ComplicationText = PlainComplicationText.Builder(this).build()
