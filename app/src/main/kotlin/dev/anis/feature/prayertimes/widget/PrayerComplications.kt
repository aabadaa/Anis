package dev.anis.feature.prayertimes.widget

import android.os.Build
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationText
import androidx.wear.watchface.complications.data.ComplicationType
import dev.anis.R
import dev.anis.feature.prayertimes.domain.PrayerStop

// What each entry in the watch face's list of widgets offers. A slot that takes several of a
// source's forms picks one by itself, so forms that lose something are a source of their own: the
// gauge, where many watch faces leave out the name, and the drawn strip.

/** Time left to the next prayer: "Dhuhr 3:28". */
class TimeLeftComplicationService : PrayerComplicationService() {
    override fun build(type: ComplicationType, content: Content): ComplicationData? = when (type) {
        ComplicationType.SHORT_TEXT -> content.shortText(content.timeLeft("^1"))
        // The name is in the text, as one-line slots leave the title out.
        ComplicationType.LONG_TEXT -> content.longText(
            text = content.timeLeft("${content.name} ${content.context.getString(R.string.prayer_in)}"),
            title = "${content.context.getString(R.string.prayer_next)} ${content.clock}",
        )
        else -> null
    }
}

/** The same as a ring or a bar that fills up to the next prayer. */
class TimeLeftGaugeComplicationService : PrayerComplicationService() {
    override val pieces = 6

    override fun build(type: ComplicationType, content: Content): ComplicationData? = when {
        type == ComplicationType.RANGED_VALUE -> content.rangedValue(content.timeLeft("^1"))
        // An older system does not know the type and never asks for it.
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && type == ComplicationType.GOAL_PROGRESS ->
            content.goalProgress(content.timeLeft("^1"))
        else -> null
    }
}

/** The hour of the next prayer: "Dhuhr 12:35". */
class PrayerTimeComplicationService : PrayerComplicationService() {
    override fun build(type: ComplicationType, content: Content): ComplicationData? = when (type) {
        ComplicationType.SHORT_TEXT -> content.shortText(content.clock.asText())
        ComplicationType.LONG_TEXT ->
            content.longText("${content.name} ${content.clock}".asText(), content.context.getString(R.string.prayer_next))
        ComplicationType.SMALL_IMAGE -> content.smallImage(content.pictures.badge(content.moment, content.zone))
        ComplicationType.MONOCHROMATIC_IMAGE -> content.monochromaticImage()
        else -> null
    }
}

/** Sunrise and maghrib on one line; in a small slot, whichever comes next. */
class SunTimesComplicationService : PrayerComplicationService() {
    override val stops = setOf(PrayerStop.SUNRISE, PrayerStop.MAGHRIB)

    override fun build(type: ComplicationType, content: Content): ComplicationData? = when (type) {
        ComplicationType.SHORT_TEXT -> content.shortText(content.clock.asText())
        ComplicationType.LONG_TEXT -> {
            val text = content.moment.dayText(content.zone, content.context::nameOf).asText()
            content.longText(text, title = null, description = text)
        }
        else -> null
    }
}

private val FIVE_PRAYERS = PrayerStop.entries.toSet() - PrayerStop.SUNRISE

/** The next prayer and the one after it today, in words. */
class TodayComplicationService : PrayerComplicationService() {
    override val stops = FIVE_PRAYERS

    override fun build(type: ComplicationType, content: Content): ComplicationData? = when (type) {
        ComplicationType.LONG_TEXT -> {
            val text = content.moment.comingText(content.zone, content.context::nameOf).asText()
            content.longText(text, content.context.getString(R.string.prayer_today), description = text)
        }
        else -> null
    }
}

/** The five prayers side by side as a picture, for wide slots. */
class TodayPictureComplicationService : PrayerComplicationService() {
    override val stops = FIVE_PRAYERS
    override val wide = true

    override fun build(type: ComplicationType, content: Content): ComplicationData? {
        val description: ComplicationText = content.moment.dayText(content.zone, content.context::nameOf).asText()
        val strip = content.pictures.strip(content.moment, content.zone)
        return when (type) {
            ComplicationType.SMALL_IMAGE -> content.smallImage(strip, description)
            ComplicationType.PHOTO_IMAGE -> content.photoImage(strip, description)
            else -> null
        }
    }
}
