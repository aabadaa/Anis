package dev.anis.feature.home.presentation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.RotaryStepper
import dev.anis.core.presentation.ornament.Emblem
import dev.anis.core.presentation.ornament.EmblemKind
import dev.anis.core.presentation.ornament.drawBead
import dev.anis.core.presentation.ornament.drawCheck
import dev.anis.core.presentation.ornament.onCircle
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.Amiri
import dev.anis.core.presentation.theme.BeadTint
import dev.anis.core.presentation.theme.BeadTints
import dev.anis.core.presentation.theme.NotoKufiArabic
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.doneSubtitleRes
import dev.anis.feature.adhkar.presentation.titleRes
import org.koin.androidx.compose.koinViewModel
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun HomeRoot(
    onOpenSession: (Session) -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is HomeAction.OnSessionClick -> onOpenSession(action.session)
                HomeAction.OnTasbihClick -> onOpenTasbih()
                HomeAction.OnSettingsClick -> onOpenSettings()
            }
        },
    )
}

/**
 * The misbaha hub: one screen with a big circle in the middle and two small ones below it, a
 * settings star between them, and the edge of the screen as one misbaha in three arcs, each
 * filled with its circle's progress. The bezel turns the circles: the next one comes to the
 * middle. Tapping a small circle brings it to the middle; tapping the middle one opens it.
 */
@Composable
fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {
    var focus by rememberSaveable { mutableStateOf(HubCircle.TASBIH) }
    val focusRequester = remember { FocusRequester() }
    val rotary = remember { RotaryStepper() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    fun open(circle: HubCircle) = onAction(
        when (circle) {
            HubCircle.TASBIH -> HomeAction.OnTasbihClick
            HubCircle.MORNING -> HomeAction.OnSessionClick(Session.MORNING)
            HubCircle.EVENING -> HomeAction.OnSessionClick(Session.EVENING)
        },
    )

    ScreenScaffold {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onRotaryScrollEvent { event ->
                    val step = rotary.step(event.verticalScrollPixels)
                    if (step != 0) focus = focus.turned(step)
                    true
                }
                .focusRequester(focusRequester)
                .focusable(),
            // Positions are measured from the left whatever the language, so the circles sit
            // where the arcs are drawn.
            contentAlignment = AbsoluteAlignment.TopLeft,
        ) {
            val s = min(maxWidth.value, maxHeight.value).dp

            BeadArcs(state, focus, Modifier.fillMaxSize())
            HubHeader(state, s)
            HubCircle.entries.forEach { circle ->
                val slot = slotOf(circle, focus)
                HubCircleButton(
                    state = state,
                    circle = circle,
                    slot = slot,
                    screen = s,
                    onClick = { if (slot == HubSlot.CENTER) open(circle) else focus = circle },
                )
            }
            SettingsStar(s) { onAction(HomeAction.OnSettingsClick) }
        }
    }
}

/** Centre and diameter of a slot, as fractions of the screen. */
private data class SlotGeometry(val x: Float, val y: Float, val diameter: Float)

private fun HubSlot.geometry(): SlotGeometry = when (this) {
    HubSlot.CENTER -> SlotGeometry(0.5f, 0.50f, 0.36f)
    HubSlot.RIGHT -> SlotGeometry(0.735f, 0.715f, 0.24f)
    HubSlot.LEFT -> SlotGeometry(0.265f, 0.715f, 0.24f)
}

/** Where a slot's arc of beads sits on the edge: its middle in degrees (0 is 3 o'clock), sweep and beads. */
private data class ArcGeometry(val mid: Float, val sweep: Float, val beads: Int, val clockGap: Float = 0f)

private fun HubSlot.arc(): ArcGeometry = when (this) {
    // The top arc leaves room for the clock.
    HubSlot.CENTER -> ArcGeometry(mid = -90f, sweep = 128f, beads = 14, clockGap = 40f)
    HubSlot.RIGHT -> ArcGeometry(mid = 38f, sweep = 76f, beads = 10)
    HubSlot.LEFT -> ArcGeometry(mid = 142f, sweep = 76f, beads = 10)
}

private val HubCircle.tint: BeadTint
    get() = when (this) {
        HubCircle.TASBIH -> BeadTints.Emerald
        HubCircle.MORNING -> BeadTints.Amber
        HubCircle.EVENING -> BeadTints.Lapis
    }

private val HubCircle.accent: Color
    get() = when (this) {
        HubCircle.TASBIH -> AnisColors.Emerald
        HubCircle.MORNING -> AnisColors.Gold
        HubCircle.EVENING -> AnisColors.Lapis
    }

private val HubCircle.emblem: EmblemKind
    get() = when (this) {
        HubCircle.TASBIH -> EmblemKind.MISBAHA
        HubCircle.MORNING -> EmblemKind.SHAMSA
        HubCircle.EVENING -> EmblemKind.CRESCENT
    }

/** The misbaha round the edge: one arc of beads beside each circle, filled with its progress. */
@Composable
private fun BeadArcs(state: HomeState, focus: HubCircle, modifier: Modifier) {
    Canvas(modifier) {
        val beadRadius = size.minDimension * 0.017f
        val ringRadius = size.minDimension / 2 - beadRadius - size.minDimension * 0.03f
        HubCircle.entries.forEach { circle ->
            val arc = slotOf(circle, focus).arc()
            val filled = (state.progressOf(circle) * arc.beads).roundToInt()
            arcDegrees(arc).forEachIndexed { i, degrees ->
                drawBead(
                    center = center.onCircle(ringRadius, degrees),
                    radius = beadRadius,
                    tint = circle.tint,
                    fill = if (i < filled) 1f else 0f,
                )
            }
        }
    }
}

/** The bead angles of [arc], clockwise, skipping [ArcGeometry.clockGap] around its middle. */
private fun arcDegrees(arc: ArcGeometry): List<Float> {
    val start = arc.mid - arc.sweep / 2
    if (arc.clockGap <= 0f) return List(arc.beads) { i -> start + i * arc.sweep / (arc.beads - 1) }
    val half = arc.beads / 2
    val side = (arc.sweep - arc.clockGap) / 2
    val step = side / (half - 1)
    return List(half) { i -> start + i * step } +
        List(arc.beads - half) { i -> arc.mid + arc.clockGap / 2 + i * step }
}

/** The app's name and today's weekday and Hijri date under the clock, or a du'a once all is done. */
@Composable
private fun HubHeader(state: HomeState, screen: Dp) {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern("EEEE · d MMMM", locale).withChronology(HijrahChronology.INSTANCE)
    }
    val done = state.allDone
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .absoluteOffset(y = screen * 0.10f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(if (done) R.string.hub_all_done_title else R.string.app_name),
            style = TextStyle(fontFamily = NotoKufiArabic, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp),
            color = AnisColors.Gold,
            maxLines = 1,
        )
        Text(
            text = if (done) stringResource(R.string.hub_all_done_subtitle) else formatter.format(HijrahDate.now()),
            style = TextStyle(fontFamily = NotoKufiArabic, fontWeight = FontWeight.Medium, fontSize = 9.5.sp, lineHeight = 13.sp),
            color = AnisColors.Parchment,
            maxLines = 1,
        )
    }
}

/** One of the three circles, gliding and growing to its [slot]. */
@Composable
private fun HubCircleButton(
    state: HomeState,
    circle: HubCircle,
    slot: HubSlot,
    screen: Dp,
    onClick: () -> Unit,
) {
    val geometry = slot.geometry()
    val motion = tween<Dp>(durationMillis = 320)
    val x by animateDpAsState(screen * geometry.x, motion, label = "x")
    val y by animateDpAsState(screen * geometry.y, motion, label = "y")
    val d by animateDpAsState(screen * geometry.diameter, motion, label = "d")
    val big = slot == HubSlot.CENTER
    val done = state.isDone(circle)
    val label = circleLabel(state, circle)

    Box(
        modifier = Modifier
            .absoluteOffset(x = x - d / 2, y = y - d / 2)
            .size(d),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(AnisColors.Ink)
                .border(if (big) 2.dp else 1.5.dp, circle.accent.copy(alpha = if (big) 1f else 0.7f), CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = label },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Emblem(circle.emblem, Modifier.size(screen * if (big) 0.085f else 0.065f))
            when (circle) {
                HubCircle.TASBIH -> {
                    BasicText(
                        text = state.tasbih.phrase.text,
                        modifier = Modifier.width(d * 0.82f),
                        style = TextStyle(
                            fontFamily = Amiri,
                            fontWeight = FontWeight.Bold,
                            color = AnisColors.Ivory,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = if (big) 14.sp else 10.sp),
                    )
                    CircleNumber(state.tasbih.count.toString(), circle.accent, if (big) 16.sp else 10.sp)
                }
                HubCircle.MORNING, HubCircle.EVENING -> {
                    val progress = state.sessionOf(if (circle == HubCircle.MORNING) Session.MORNING else Session.EVENING)
                    Text(
                        text = stringResource(if (circle == HubCircle.MORNING) R.string.hub_morning else R.string.hub_evening),
                        style = TextStyle(
                            fontFamily = NotoKufiArabic,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (big) 13.sp else 10.sp,
                            lineHeight = if (big) 18.sp else 14.sp,
                        ),
                        color = AnisColors.Ivory,
                        maxLines = 1,
                    )
                    if (progress.loaded && !done) {
                        CircleNumber(
                            stringResource(R.string.hub_count, progress.doneCount, progress.adhkar.size),
                            AnisColors.Parchment,
                            if (big) 12.sp else 9.sp,
                        )
                    }
                }
            }
        }
        if (done) {
            DoneBadge(
                color = circle.accent,
                modifier = Modifier
                    .size(screen * 0.08f)
                    .align(if (slot == HubSlot.LEFT) Alignment.TopStart else Alignment.TopEnd)
                    .absoluteOffset(x = if (slot == HubSlot.LEFT) -screen * 0.01f else screen * 0.01f),
            )
        }
    }
}

@Composable
private fun CircleNumber(text: String, color: Color, size: TextUnit) {
    Text(
        text = text,
        style = TextStyle(fontFamily = NotoKufiArabic, fontWeight = FontWeight.Bold, fontSize = size, lineHeight = size * 1.3f),
        color = color,
        maxLines = 1,
    )
}

/** A check in a disc of the circle's colour, ringed in black so it stands off the circle. */
@Composable
private fun DoneBadge(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        drawCircle(AnisColors.Black, size.minDimension / 2)
        drawCircle(color, size.minDimension / 2 - 1.5.dp.toPx())
        inset(size.minDimension * 0.16f) {
            drawCheck(AnisColors.OnGold, strokeWidth = size.minDimension * 0.15f)
        }
    }
}

/** The settings star at the bottom, between the two small circles. */
@Composable
private fun SettingsStar(screen: Dp, onClick: () -> Unit) {
    val d = screen * 0.15f
    val label = stringResource(R.string.settings)
    Box(
        modifier = Modifier
            .absoluteOffset(x = screen * 0.5f - d / 2, y = screen * 0.845f - d / 2)
            .size(d)
            .clip(CircleShape)
            .background(AnisColors.InkLow)
            .border(1.dp, AnisColors.Gold.copy(alpha = 0.5f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Emblem(EmblemKind.STAR_GEAR, Modifier.size(d * 0.55f))
    }
}

@Composable
private fun circleLabel(state: HomeState, circle: HubCircle): String = when (circle) {
    HubCircle.TASBIH -> stringResource(R.string.tasbih) + ", " + state.tasbih.phrase.text + ", " + state.tasbih.count
    HubCircle.MORNING, HubCircle.EVENING -> {
        val session = if (circle == HubCircle.MORNING) Session.MORNING else Session.EVENING
        val progress = state.sessionOf(session)
        if (state.isDone(circle)) {
            stringResource(session.doneSubtitleRes())
        } else {
            stringResource(session.titleRes()) + ", " +
                stringResource(R.string.progress_format, progress.doneCount, progress.adhkar.size)
        }
    }
}
