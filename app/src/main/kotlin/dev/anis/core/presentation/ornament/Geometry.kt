package dev.anis.core.presentation.ornament

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The inner radius of the 8-point star made of two squares (the khatam), as a share of its outer
 * radius: cos 45° / cos 22.5°. Its 16 sides are then all the same length.
 */
const val KHATAM_INNER = 0.7654f

/** The point at [degrees] on the circle of [radius] around this centre. 0° is 3 o'clock, −90° is 12. */
fun Offset.onCircle(radius: Float, degrees: Float): Offset {
    val a = degrees * PI / 180.0
    return Offset(x + radius * cos(a).toFloat(), y + radius * sin(a).toFloat())
}

/** A star of [points] points between [outer] and [inner] radii, its first point at [startDegrees]. */
fun starPath(center: Offset, outer: Float, inner: Float, points: Int, startDegrees: Float = -90f): Path =
    Path().apply {
        val step = 180f / points
        for (i in 0 until points * 2) {
            val p = center.onCircle(if (i % 2 == 0) outer else inner, startDegrees + i * step)
            if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
        close()
    }

/** The khatam: the 8-point star of two squares, one turned 45° on the other. */
fun khatamPath(center: Offset, radius: Float, startDegrees: Float = -90f): Path =
    starPath(center, radius, radius * KHATAM_INNER, 8, startDegrees)

/**
 * A crescent: a disc of [radius] with a smaller disc cut from it, its centre moved [shift] radii
 * towards [biteDegrees].
 */
fun crescentPath(
    center: Offset,
    radius: Float,
    biteDegrees: Float = -40f,
    shift: Float = 0.42f,
    biteRadius: Float = 0.82f,
): Path {
    val disc = Path().apply { addOval(Rect(center, radius)) }
    val bite = Path().apply { addOval(Rect(center.onCircle(radius * shift, biteDegrees), radius * biteRadius)) }
    return Path().apply { op(disc, bite, PathOperation.Difference) }
}
