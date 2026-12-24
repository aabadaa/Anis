package dev.anis.feature.prayertimes.presentation.times

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.anis.feature.prayertimes.domain.PrayerStop
import kotlin.math.cos
import kotlin.math.sin

/** Where the sun is at each time: under, on or above the horizon, and the moon for isha. */
@Composable
fun PrayerGlyph(stop: PrayerStop, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) { prayerGlyph(stop, color) }
}

/** The same drawing for the widgets, which are pictures and not composables. */
fun DrawScope.prayerGlyph(stop: PrayerStop, color: Color) {
    val r = size.minDimension / 2
    when (stop) {
        // First light: a glow over the horizon, no sun yet.
        PrayerStop.FAJR -> {
            horizon(color, r)
            arc(color, r, 0.32f)
            arc(color, r, 0.66f)
        }
        PrayerStop.SUNRISE -> {
            horizon(color, r)
            halfSun(color, r, filled = true)
            rays(color, r, center.copy(y = horizonY(r)), 180..360 step 45)
        }
        PrayerStop.DHUHR -> {
            drawCircle(color, r * 0.42f)
            rays(color, r, center, 0..315 step 45)
        }
        // The sun has passed its height: lower, with rays on one side.
        PrayerStop.ASR -> {
            drawCircle(color, r * 0.42f, style = Stroke(r * 0.16f))
            rays(color, r, center, 0..315 step 45)
        }
        PrayerStop.MAGHRIB -> {
            horizon(color, r)
            halfSun(color, r, filled = false)
        }
        PrayerStop.ISHA -> crescent(color, r)
    }
}

private fun DrawScope.horizonY(r: Float) = center.y + r * 0.42f

private fun DrawScope.horizon(color: Color, r: Float) {
    val y = horizonY(r)
    drawLine(color, Offset(center.x - r * 0.92f, y), Offset(center.x + r * 0.92f, y), r * 0.15f, StrokeCap.Round)
}

private fun DrawScope.arc(color: Color, r: Float, radius: Float) {
    val c = Offset(center.x, horizonY(r))
    val rect = Rect(c, r * radius)
    drawArc(color, 200f, 140f, false, rect.topLeft, rect.size, style = Stroke(r * 0.14f, cap = StrokeCap.Round))
}

private fun DrawScope.halfSun(color: Color, r: Float, filled: Boolean) {
    val rect = Rect(Offset(center.x, horizonY(r)), r * 0.46f)
    if (filled) {
        drawArc(color, 180f, 180f, true, rect.topLeft, rect.size)
    } else {
        drawArc(color, 180f, 180f, false, rect.topLeft, rect.size, style = Stroke(r * 0.16f))
    }
}

private fun DrawScope.rays(color: Color, r: Float, from: Offset, degrees: IntProgression) {
    degrees.forEach { angle ->
        val a = Math.toRadians(angle.toDouble())
        val direction = Offset(cos(a).toFloat(), sin(a).toFloat())
        drawLine(color, from + direction * (r * 0.68f), from + direction * (r * 0.92f), r * 0.14f, StrokeCap.Round)
    }
}

private fun DrawScope.crescent(color: Color, r: Float) {
    val moon = Path().apply { addOval(Rect(center, r * 0.8f)) }
    val bite = Path().apply { addOval(Rect(Offset(center.x + r * 0.38f, center.y - r * 0.24f), r * 0.66f)) }
    drawPath(Path().apply { op(moon, bite, PathOperation.Difference) }, color)
}
