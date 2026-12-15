package dev.anis.core.presentation.ornament

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.BeadTint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Gold that catches the light at the top left, as on a gilded medallion. */
fun goldLeaf(center: Offset, radius: Float): Brush = Brush.radialGradient(
    colors = listOf(AnisColors.GoldLight, AnisColors.Gold, AnisColors.GoldDeep),
    center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f),
    radius = radius * 1.5f,
)

/**
 * One bead of a misbaha. [fill] 0 is an empty, dark bead and 1 a polished bead of [tint]; in
 * between it fills and swells a little, so a count feels like a bead pushed along the string.
 */
fun DrawScope.drawBead(
    center: Offset,
    radius: Float,
    tint: BeadTint,
    fill: Float = 1f,
    empty: Color = AnisColors.InkHigh,
) {
    drawCircle(color = empty, radius = radius, center = center)
    drawCircle(
        color = tint.deep.copy(alpha = 0.9f),
        radius = radius - 0.5.dp.toPx(),
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
    if (fill <= 0f) return
    val r = radius * (1f + 0.22f * sin(fill * PI).toFloat())
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tint.light, tint.base, tint.deep),
            center = Offset(center.x - r * 0.35f, center.y - r * 0.4f),
            radius = r * 1.5f,
        ),
        radius = r,
        center = center,
        alpha = fill,
    )
    drawCircle(
        color = tint.fleck.copy(alpha = 0.75f * fill),
        radius = r * 0.24f,
        center = Offset(center.x - r * 0.34f, center.y - r * 0.38f),
    )
}

/** The shamsa, the "little sun" medallion of Mushaf illumination: rays, a gold ring and a khatam. */
fun DrawScope.drawShamsa(center: Offset, radius: Float) {
    val gold = goldLeaf(center, radius)
    val rays = starPath(center, radius, radius * 0.74f, 16)
    val hole = Path().apply { addOval(Rect(center, radius * 0.62f)) }
    drawPath(Path().apply { op(rays, hole, PathOperation.Difference) }, gold)
    drawCircle(AnisColors.Gold, radius * 0.62f, center, style = Stroke(width = radius * 0.07f))
    drawPath(khatamPath(center, radius * 0.44f), gold)
}

/** A crescent with a small gold star in its arms, for the evening. */
fun DrawScope.drawCrescentAndStar(center: Offset, radius: Float) {
    val moonCenter = Offset(center.x - radius * 0.12f, center.y + radius * 0.06f)
    val silver = Brush.linearGradient(
        colors = listOf(AnisColors.LapisLight, Color(0xFF93A9EC)),
        start = Offset(center.x - radius, center.y - radius),
        end = Offset(center.x + radius, center.y + radius),
    )
    drawPath(crescentPath(moonCenter, radius * 0.86f, biteDegrees = -35f, shift = 0.40f, biteRadius = 0.80f), silver)
    val starCenter = center.onCircle(radius * 0.52f, -38f)
    drawPath(khatamPath(starCenter, radius * 0.26f), goldLeaf(starCenter, radius * 0.26f))
}

/** The completion medallion for the evening: a large crescent and two stars. */
fun DrawScope.drawCrescentAndStars(center: Offset, radius: Float) {
    drawCrescentAndStar(center, radius)
    val small = Offset(center.x + radius * 0.47f, center.y + radius * 0.13f)
    drawPath(khatamPath(small, radius * 0.1f), goldLeaf(small, radius * 0.1f))
}

/** A loop of prayer beads with its larger imam bead and tassel, for the free tasbih. */
fun DrawScope.drawMisbaha(center: Offset, radius: Float, tint: BeadTint) {
    val loopCenter = Offset(center.x, center.y - radius * 0.14f)
    val loopRadius = radius * 0.56f
    val beadRadius = radius * 0.15f
    drawCircle(tint.deep, loopRadius, loopCenter, style = Stroke(width = radius * 0.06f))
    val beads = 10
    for (i in 1..beads) {
        drawBead(loopCenter.onCircle(loopRadius, 90f + 360f * i / (beads + 1)), beadRadius, tint)
    }
    val imamTop = loopCenter.y + loopRadius - beadRadius * 0.2f
    val imamHeight = beadRadius * 2.6f
    val imamWidth = beadRadius * 1.6f
    drawOval(
        brush = Brush.verticalGradient(listOf(tint.light, tint.base, tint.deep), startY = imamTop, endY = imamTop + imamHeight),
        topLeft = Offset(center.x - imamWidth / 2, imamTop),
        size = Size(imamWidth, imamHeight),
    )
    val tasselTop = Offset(center.x, imamTop + imamHeight)
    val tasselEnd = center.y + radius * 0.98f
    for (dx in listOf(-0.16f, 0f, 0.16f)) {
        drawLine(
            color = tint.base,
            start = tasselTop,
            end = Offset(center.x + radius * dx, tasselEnd),
            strokeWidth = radius * 0.07f,
            cap = StrokeCap.Round,
        )
    }
}

/** An 8-point star with a hole, which reads as a gear: settings. */
fun DrawScope.drawStarGear(center: Offset, radius: Float, color: Color) {
    val stroke = Stroke(width = radius * 0.16f, join = StrokeJoin.Round)
    drawPath(khatamPath(center, radius * 0.92f), color, style = stroke)
    drawCircle(color, radius * 0.30f, center, style = stroke)
}

/** A check mark on a 24-unit grid, scaled to the canvas. */
fun DrawScope.drawCheck(color: Color, strokeWidth: Float = size.minDimension * 0.12f) {
    val s = size.minDimension / 24f
    val path = Path().apply {
        moveTo(5f * s, 12.5f * s)
        lineTo(10f * s, 17.5f * s)
        lineTo(19f * s, 7.5f * s)
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A bell on a 24-unit grid. [crossed] strikes it through: the round buzz is off. */
fun DrawScope.drawBell(color: Color, crossed: Boolean = false, cut: Color = AnisColors.Ink) {
    val s = size.minDimension / 24f
    val body = Path().apply {
        moveTo(6.5f * s, 16.2f * s)
        lineTo(6.5f * s, 11f * s)
        cubicTo(6.5f * s, 7.6f * s, 8.9f * s, 5.2f * s, 12f * s, 5.2f * s)
        cubicTo(15.1f * s, 5.2f * s, 17.5f * s, 7.6f * s, 17.5f * s, 11f * s)
        lineTo(17.5f * s, 16.2f * s)
        lineTo(19.6f * s, 18.4f * s)
        lineTo(4.4f * s, 18.4f * s)
        close()
    }
    drawPath(body, color)
    drawCircle(color, 1.2f * s, Offset(12f * s, 4.3f * s))
    drawCircle(color, 1.8f * s, Offset(12f * s, 20.4f * s))
    if (crossed) {
        drawLine(cut, Offset(3.5f * s, 3.5f * s), Offset(20.5f * s, 20.5f * s), strokeWidth = 4.2f * s, cap = StrokeCap.Round)
        drawLine(color, Offset(3.5f * s, 3.5f * s), Offset(20.5f * s, 20.5f * s), strokeWidth = 1.9f * s, cap = StrokeCap.Round)
    }
}

/** An arrow running anticlockwise round a circle (↺) on a 24-unit grid: reset. */
fun DrawScope.drawReset(color: Color) {
    val s = size.minDimension / 24f
    val r = 7f * s
    val c = Offset(12f * s, 12f * s)
    val start = -60f
    val sweep = -290f
    drawArc(
        color = color,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2, r * 2),
        style = Stroke(width = 2.2f * s, cap = StrokeCap.Round),
    )
    // The head sits on the arc's end and points along it, anticlockwise.
    val end = (start + sweep) * PI.toFloat() / 180f
    val along = Offset(sin(end), -cos(end))
    val across = Offset(cos(end), sin(end))
    val base = c.onCircle(r, start + sweep) - along * (1.2f * s)
    val tip = base + along * (4.2f * s)
    val left = base + across * (2.6f * s)
    val right = base - across * (2.6f * s)
    drawPath(
        Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(left.x, left.y)
            lineTo(right.x, right.y)
            close()
        },
        color,
    )
}
