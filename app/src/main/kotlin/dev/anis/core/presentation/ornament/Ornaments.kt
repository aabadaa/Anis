package dev.anis.core.presentation.ornament

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.AnisType
import dev.anis.core.presentation.theme.BeadTints
import dev.anis.core.presentation.theme.NotoKufiArabic

/** The drawn emblems: one per part of the app. */
enum class EmblemKind {
    /** The shamsa, a sun medallion: morning adhkar. */
    SHAMSA,

    /** A crescent with a star: evening adhkar. */
    CRESCENT,

    /** A loop of prayer beads: the free tasbih. */
    MISBAHA,

    /** An 8-point star read as a gear: settings. */
    STAR_GEAR,
}

/**
 * An [EmblemKind] drawn in gold, lapis or emerald. With [progress] it sits inside a thin ring
 * that fills in [progressColor], as on the home cards.
 */
@Composable
fun Emblem(
    kind: EmblemKind,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    progressColor: Color = AnisColors.Gold,
) {
    Canvas(modifier) {
        var radius = size.minDimension / 2
        if (progress != null) {
            val stroke = 1.4.dp.toPx()
            val ring = radius - stroke / 2
            val topLeft = Offset(center.x - ring, center.y - ring)
            drawCircle(AnisColors.BronzeDeep, ring, center, style = Stroke(stroke))
            val p = progress.coerceIn(0f, 1f)
            if (p > 0f) {
                drawArc(
                    progressColor, -90f, 360f * p, false, topLeft, Size(ring * 2, ring * 2),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            radius = (radius - stroke) * 0.8f
        } else {
            radius *= 0.96f
        }
        when (kind) {
            EmblemKind.SHAMSA -> drawShamsa(center, radius)
            EmblemKind.CRESCENT -> drawCrescentAndStar(center, radius)
            EmblemKind.MISBAHA -> drawMisbaha(center, radius, BeadTints.Emerald)
            EmblemKind.STAR_GEAR -> drawStarGear(center, radius, AnisColors.Parchment)
        }
    }
}

/** The state of a dhikr's number badge in a session list. */
enum class BadgeState { OPEN, CURRENT, DONE }

/**
 * A dhikr's number inside a khatam, the 8-point star: dark when open, outlined in gold for the
 * one to count next, and solid gold with a tick when done.
 */
@Composable
fun StarBadge(number: String, state: BadgeState, modifier: Modifier = Modifier, size: Dp = 30.dp) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val r = this.size.minDimension / 2 - 1.dp.toPx()
            val star = khatamPath(center, r)
            when (state) {
                BadgeState.DONE -> drawPath(star, goldLeaf(center, r))
                BadgeState.CURRENT -> {
                    drawPath(star, AnisColors.Ink)
                    drawPath(star, AnisColors.Gold, style = Stroke(1.2.dp.toPx(), join = StrokeJoin.Round))
                }
                BadgeState.OPEN -> {
                    drawPath(star, AnisColors.InkHigh)
                    drawPath(star, AnisColors.Bronze, style = Stroke(1.dp.toPx(), join = StrokeJoin.Round))
                }
            }
        }
        if (state == BadgeState.DONE) {
            Canvas(Modifier.size(size * 0.44f)) { drawCheck(AnisColors.OnGold, strokeWidth = 2.2.dp.toPx()) }
        } else {
            Text(
                text = number,
                color = if (state == BadgeState.CURRENT) AnisColors.Gold else AnisColors.Ivory,
                fontFamily = NotoKufiArabic,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 1,
            )
        }
    }
}

/** A gold hairline with a small khatam at its centre, under titles. */
@Composable
fun StarDivider(modifier: Modifier = Modifier, width: Dp = 96.dp) {
    Canvas(modifier.width(width).height(7.dp)) {
        val y = size.height / 2
        val star = 3.25.dp.toPx()
        val gap = 2.dp.toPx()
        val line = 1.dp.toPx()
        val leftEnd = center.x - star - gap
        val rightStart = center.x + star + gap
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, AnisColors.Gold.copy(alpha = 0.8f)), startX = 0f, endX = leftEnd),
            start = Offset(0f, y),
            end = Offset(leftEnd, y),
            strokeWidth = line,
        )
        drawLine(
            brush = Brush.horizontalGradient(listOf(AnisColors.Gold.copy(alpha = 0.8f), Color.Transparent), startX = rightStart, endX = size.width),
            start = Offset(rightStart, y),
            end = Offset(size.width, y),
            strokeWidth = line,
        )
        drawPath(khatamPath(center, star), AnisColors.Gold)
    }
}

/**
 * A screen title: an optional emblem beside the gilded title, an optional line under it, and a
 * star divider.
 */
@Composable
fun OrnateHeader(
    title: String,
    modifier: Modifier = Modifier,
    emblem: EmblemKind? = null,
    subtitle: String? = null,
    subtitleStyle: TextStyle? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            if (emblem != null) Emblem(emblem, Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(brush = AnisColors.GoldLeaf, fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = subtitleStyle ?: MaterialTheme.typography.labelSmall,
                color = AnisColors.Parchment,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        StarDivider(Modifier.padding(top = 2.dp))
    }
}

/** The app's name between two small stars, gilded, at the top of the home screen. */
@Composable
fun AppTitle(name: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallStar(Modifier.size(9.dp))
        Text(text = name, style = AnisType.AppTitle.copy(brush = AnisColors.GoldLeaf))
        SmallStar(Modifier.size(9.dp))
    }
}

/** A small gold khatam. */
@Composable
fun SmallStar(modifier: Modifier = Modifier, color: Color = AnisColors.Gold) {
    Canvas(modifier) { drawPath(khatamPath(center, size.minDimension / 2), color) }
}

/** A bell glyph; [crossed] when the round buzz is off. */
@Composable
fun BellGlyph(color: Color, modifier: Modifier = Modifier, crossed: Boolean = false, cut: Color = AnisColors.Ink) {
    Canvas(modifier) { drawBell(color, crossed, cut) }
}

/** A reset glyph, an arrow running anticlockwise round a circle. */
@Composable
fun ResetGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) { drawReset(color) }
}

/** The medallion at the end of a session: a shamsa in the morning, a crescent and stars in the evening. */
@Composable
fun SessionMedallion(evening: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2
        if (evening) drawCrescentAndStars(center, r) else drawShamsa(center, r)
    }
}
