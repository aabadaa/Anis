package dev.anis.feature.prayertimes.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.drawable.Icon
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.res.ResourcesCompat
import dev.anis.R
import dev.anis.core.domain.AppLanguage
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.feature.prayertimes.domain.PrayerMoment
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.presentation.times.prayerGlyph
import java.io.ByteArrayOutputStream
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

/**
 * The widgets that are pictures. A picture cannot tick, so it only ever holds hours, never the time
 * left. One update carries two days of them, and a system message holds little, so they are sent as WebP of
 * a few kilobytes each.
 */
class PrayerPictures(context: Context, private val language: AppLanguage) {

    private val typeface = ResourcesCompat.getFont(context, R.font.noto_kufi_arabic)
    private val names = PrayerStop.entries.associateWith { context.nameOf(it) }

    /** For a round slot that takes only pictures: the icon, the name and the hour. */
    fun badge(moment: PrayerMoment, zone: ZoneId): Icon {
        val next = moment.next
        val clock = next.clockText(zone)
        val name = names.getValue(next.stop)
        return picture("badge ${next.stop} $name $clock", BADGE, BADGE) {
            drawCircle(AnisColors.Ink)
            glyph(next.stop, AnisColors.Gold, centerX = BADGE / 2f, top = 20f, side = 46f)
            text(name, BADGE / 2f, baseline = 104f, size = 34f, AnisColors.Gold, maxWidth = 140f)
            text(clock, BADGE / 2f, baseline = 148f, size = 40f, AnisColors.Ivory, maxWidth = 130f)
        }
    }

    /** The prayers of the day side by side, from the side the language starts at. */
    fun strip(moment: PrayerMoment, zone: ZoneId): Icon {
        val clocks = moment.day.map { it.clockText(zone) }
        val words = moment.day.map { names.getValue(it.stop) }
        return picture("strip $language ${moment.next.stop} $words $clocks", STRIP_WIDTH, STRIP_HEIGHT) {
            // Columns as wide as their words need, and one text size for all of them.
            val wanted = moment.day.indices.map { index ->
                maxOf(paint(NAME).measureText(words[index]), paint(CLOCK).measureText(clocks[index])) + GAP
            }
            val scale = minOf(1f, size.width / wanted.sum())
            val spare = (size.width - wanted.sum() * scale) / wanted.size
            val order = moment.day.indices.let { if (language == AppLanguage.ARABIC) it.reversed() else it }
            var left = 0f
            for (index in order) {
                val time = moment.day[index]
                val width = wanted[index] * scale + spare
                val x = left + width / 2
                left += width
                val isNext = time == moment.next
                val passed = moment.isPassed(time)
                val accent = if (passed) AnisColors.DimText else AnisColors.Gold
                val hour = if (isNext) AnisColors.Gold else if (passed) AnisColors.DimText else AnisColors.Ivory
                text(words[index], x, baseline = 38f, size = NAME * scale, hour, maxWidth = width)
                glyph(time.stop, accent, centerX = x, top = 54f, side = 42f)
                text(clocks[index], x, baseline = 136f, size = CLOCK * scale, hour, maxWidth = width)
            }
        }
    }

    /** A few words in place of [badge] or [strip], such as "Set your city". */
    fun message(text: String, wide: Boolean): Icon {
        val width = if (wide) STRIP_WIDTH else BADGE
        val height = if (wide) STRIP_HEIGHT else BADGE
        return picture("message $wide $text", width, height) {
            if (!wide) drawCircle(AnisColors.Ink)
            text(text, width / 2f, baseline = height / 2f + 12, size = 40f, AnisColors.Gold, maxWidth = width - 24f)
        }
    }

    /**
     * [key] holds the words drawn, not only the language: while the language is being switched the
     * two can disagree for a moment, and the picture would keep the old words.
     */
    private fun picture(key: String, width: Int, height: Int, draw: DrawScope.() -> Unit): Icon {
        // Two days of strips and badges in two languages stay well under this.
        if (cache.size > MAX_CACHED) cache.clear()
        val file = cache.getOrPut(key) {
            val image = ImageBitmap(width, height)
            CanvasDrawScope().draw(
                Density(1f),
                LayoutDirection.Ltr,
                Canvas(image),
                Size(width.toFloat(), height.toFloat()),
                draw,
            )
            ByteArrayOutputStream().also { image.asAndroidBitmap().compress(Bitmap.CompressFormat.WEBP_LOSSY, 80, it) }.toByteArray()
        }
        return Icon.createWithData(file, 0, file.size)
    }

    private fun DrawScope.glyph(stop: PrayerStop, color: Color, centerX: Float, top: Float, side: Float) =
        translate(centerX - side / 2, top) {
            CanvasDrawScope().draw(this, layoutDirection, drawContext.canvas, Size(side, side)) { prayerGlyph(stop, color) }
        }

    /** Centred on [x], and made smaller rather than cut when wider than [maxWidth]. */
    private fun DrawScope.text(value: String, x: Float, baseline: Float, size: Float, color: Color, maxWidth: Float) {
        val paint = paint(fitting(value, size, maxWidth)).apply { this.color = color.toArgb() }
        drawIntoCanvas { it.nativeCanvas.drawText(value, x, baseline, paint) }
    }

    private fun fitting(value: String, size: Float, maxWidth: Float): Float =
        size * minOf(1f, maxWidth / paint(size).measureText(value))

    private fun paint(size: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = this@PrayerPictures.typeface
        fontVariationSettings = "'wght' 600"
        textAlign = Paint.Align.CENTER
        textSize = size
    }

    private companion object {
        const val BADGE = 180
        const val STRIP_WIDTH = 480
        const val STRIP_HEIGHT = 150
        const val NAME = 33f
        const val CLOCK = 36f
        const val GAP = 12f
        const val MAX_CACHED = 64
        val cache = ConcurrentHashMap<String, ByteArray>()
    }
}
