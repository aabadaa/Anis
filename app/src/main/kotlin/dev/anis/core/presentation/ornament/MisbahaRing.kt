package dev.anis.core.presentation.ornament

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.anis.core.presentation.LocalDimmed
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.BeadTint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/** Up to this many counts a ring is drawn as beads; above it, as a thread with one moving bead. */
const val MAX_BEADS = 40

/** The beads of a round when there is no target: the ring keeps turning in rounds of 33. */
const val ENDLESS_ROUND = 33

/**
 * How [count] fills a ring for [target]: [filled] of [of] beads. A ring is full, and [complete],
 * at the end of each round, and starts again from empty on the next count. Without a target
 * (0 or less) it turns in rounds of [ENDLESS_ROUND] and is never complete.
 */
data class RingFill(val filled: Int, val of: Int, val complete: Boolean) {
    companion object {
        fun of(count: Int, target: Int): RingFill = when {
            target <= 0 -> RingFill(count.coerceAtLeast(0) % ENDLESS_ROUND, ENDLESS_ROUND, complete = false)
            count > 0 && count % target == 0 -> RingFill(target, target, complete = true)
            else -> RingFill(count.coerceAtLeast(0) % target, target, complete = false)
        }
    }

    /** True when the ring shows one bead per count. */
    val usesBeads: Boolean get() = of in 1..MAX_BEADS
}

/**
 * A misbaha around the edge of a round screen, filling as [count] grows towards [target].
 * Up to [MAX_BEADS] it is a string of beads, one per count; above that a thread with a bead that
 * moves along it. It leaves [gapDegrees] open at the top for the clock, fills clockwise like a
 * clockwise bezel click, swells each bead as it is counted, and sends a glow round the ring when
 * the target is reached. With [outline], as on a dimmed counting screen, it is drawn in thin lines only.
 */
@Composable
fun MisbahaRing(
    count: Int,
    target: Int,
    tint: BeadTint,
    modifier: Modifier = Modifier,
    gapDegrees: Float = 56f,
    emptyBead: Color = AnisColors.InkHigh,
    celebrateOnStart: Boolean = false,
    outline: Boolean = LocalDimmed.current,
) {
    val fill = RingFill.of(count, target)
    val shown = remember { Animatable(fill.filled.toFloat()) }
    LaunchedEffect(fill.filled, fill.of) {
        val to = fill.filled.toFloat()
        // A count or an undo moves one bead; a reset or a new round jumps.
        if (abs(to - shown.value) <= 1.5f) {
            shown.animateTo(to, tween(220, easing = FastOutSlowInEasing))
        } else {
            shown.snapTo(to)
        }
    }

    val sweep = remember { Animatable(GLOW_DONE) }
    var wasComplete by remember { mutableStateOf(fill.complete && !celebrateOnStart) }
    LaunchedEffect(fill.complete) {
        if (fill.complete && !wasComplete) {
            sweep.snapTo(GLOW_START)
            sweep.animateTo(GLOW_DONE, tween(900, easing = LinearEasing))
        }
        wasComplete = fill.complete
    }

    Canvas(
        modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(fill.filled.toFloat(), 0f..fill.of.toFloat())
        },
    ) {
        val span = 360f - gapDegrees
        val start = -90f + gapDegrees / 2
        val outer = size.minDimension / 2 - 2.dp.toPx()
        if (outline) {
            drawOutlineRing(shown.value, fill, start, span, outer, tint)
        } else if (fill.usesBeads) {
            val next = if (!fill.complete && fill.filled < fill.of) fill.filled else -1
            drawBeadRing(shown.value, fill.of, next, start, span, outer, tint, emptyBead, sweep.value)
        } else {
            drawThreadRing(shown.value, fill.of, start, span, outer, tint, sweep.value)
        }
    }
}

private const val GLOW_START = -0.3f
private const val GLOW_DONE = 1.3f

private fun DrawScope.drawBeadRing(
    shown: Float,
    beads: Int,
    next: Int,
    start: Float,
    span: Float,
    outer: Float,
    tint: BeadTint,
    empty: Color,
    sweep: Float,
) {
    val maxRadius = 6.dp.toPx()
    val arc = (2 * PI * (outer - maxRadius) * span / 360f).toFloat()
    val radius = min(maxRadius, arc / beads * 0.36f)
    val ring = outer - radius
    drawArc(
        color = tint.deep.copy(alpha = 0.6f),
        startAngle = start,
        sweepAngle = span,
        useCenter = false,
        topLeft = Offset(center.x - ring, center.y - ring),
        size = Size(ring * 2, ring * 2),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
    )
    for (i in 0 until beads) {
        val t = (i + 0.5f) / beads
        val p = center.onCircle(ring, start + span * t)
        val glow = (1f - abs(t - sweep) * 5f).coerceIn(0f, 1f)
        if (glow > 0f) drawCircle(tint.light.copy(alpha = 0.45f * glow), radius * 2.1f, p)
        drawBead(p, radius, tint, fill = (shown - i).coerceIn(0f, 1f), empty = empty)
        if (i == next) {
            drawCircle(
                color = tint.base.copy(alpha = 0.85f),
                radius = radius + 2.dp.toPx(),
                center = p,
                style = Stroke(width = 0.8.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawThreadRing(
    shown: Float,
    target: Int,
    start: Float,
    span: Float,
    outer: Float,
    tint: BeadTint,
    sweep: Float,
) {
    val headRadius = 5.5.dp.toPx()
    val ring = outer - headRadius
    val topLeft = Offset(center.x - ring, center.y - ring)
    val arcSize = Size(ring * 2, ring * 2)
    val fraction = (shown / target).coerceIn(0f, 1f)

    val glow = (1f - abs(0.5f - (sweep - GLOW_START) / (GLOW_DONE - GLOW_START)) * 2f).coerceIn(0f, 1f)
    if (glow > 0f && sweep < GLOW_DONE) {
        drawArc(
            tint.light.copy(alpha = 0.35f * glow), start, span, false, topLeft, arcSize,
            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
        )
    }
    drawArc(
        tint.deep.copy(alpha = 0.55f), start, span, false, topLeft, arcSize,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )
    for (k in 1..9) {
        drawCircle(tint.base.copy(alpha = 0.6f), 1.5.dp.toPx(), center.onCircle(ring, start + span * k / 10f))
    }
    if (fraction > 0f) {
        drawArc(
            tint.deep, start, span * fraction, false, topLeft, arcSize,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            tint.base, start, span * fraction, false, topLeft, arcSize,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
    // The bead swells as it moves on by one count.
    val pop = 1f + 0.22f * sin(PI * (shown - floor(shown))).toFloat()
    drawBead(center.onCircle(ring, start + span * fraction), headRadius * pop, tint)
}

/**
 * The dimmed ring: a dark thread with hollow beads, the counted ones ringed in the stone's colour;
 * above [MAX_BEADS], the thread is traced in that colour up to the count. Few lit pixels, no glow.
 */
private fun DrawScope.drawOutlineRing(
    shown: Float,
    fill: RingFill,
    start: Float,
    span: Float,
    outer: Float,
    tint: BeadTint,
) {
    val line = 1.dp.toPx()
    val maxRadius = if (fill.usesBeads) 6.dp.toPx() else 5.5.dp.toPx()
    val arc = (2 * PI * (outer - maxRadius) * span / 360f).toFloat()
    val radius = if (fill.usesBeads) min(maxRadius, arc / fill.of * 0.36f) else maxRadius
    val ring = outer - radius
    val topLeft = Offset(center.x - ring, center.y - ring)
    val arcSize = Size(ring * 2, ring * 2)
    drawArc(AnisColors.DimLine, start, span, false, topLeft, arcSize, style = Stroke(width = line, cap = StrokeCap.Round))
    if (fill.usesBeads) {
        for (i in 0 until fill.of) {
            val p = center.onCircle(ring, start + span * (i + 0.5f) / fill.of)
            val counted = shown - i >= 0.5f
            drawCircle(
                color = if (counted) tint.base else AnisColors.DimLine,
                radius = radius - line,
                center = p,
                style = Stroke(width = if (counted) line * 1.3f else line),
            )
        }
    } else {
        val fraction = (shown / fill.of).coerceIn(0f, 1f)
        if (fraction > 0f) {
            drawArc(tint.base, start, span * fraction, false, topLeft, arcSize, style = Stroke(width = line * 1.5f, cap = StrokeCap.Round))
        }
        drawCircle(tint.base, radius - line, center.onCircle(ring, start + span * fraction), style = Stroke(width = line * 1.3f))
    }
}
