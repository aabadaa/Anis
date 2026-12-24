package dev.anis.feature.prayertimes.widget

import android.content.Context
import android.content.res.Resources
import android.view.View
import androidx.annotation.OptIn
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders.DpProp
import androidx.wear.protolayout.DimensionBuilders.HorizontalLayoutConstraint
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_BOLD
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_MEDIUM
import androidx.wear.protolayout.LayoutElementBuilders.FontStyle
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_LEFT
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_RIGHT
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.TEXT_OVERFLOW_ELLIPSIZE
import androidx.wear.protolayout.LayoutElementBuilders.Text
import androidx.wear.protolayout.ModifiersBuilders.Background
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ModifiersBuilders.Corner
import androidx.wear.protolayout.ModifiersBuilders.Modifiers
import androidx.wear.protolayout.ModifiersBuilders.Padding
import androidx.wear.protolayout.ModifiersBuilders.Semantics
import androidx.wear.protolayout.TypeBuilders.StringLayoutConstraint
import androidx.wear.protolayout.TypeBuilders.StringProp
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInstant
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInt32
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicString
import androidx.wear.protolayout.expression.ProtoLayoutExperimental
import dev.anis.R
import dev.anis.core.domain.AppLanguage
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.feature.prayertimes.domain.City
import dev.anis.feature.prayertimes.domain.PrayerMoment
import dev.anis.feature.prayertimes.domain.PrayerTime
import java.text.DecimalFormatSymbols
import java.time.Duration
import java.time.Instant

/**
 * Draws the tile in gold on black. Tiles are drawn by the system, which has none of the app's
 * fonts and lays rows out in the watch's direction, not the app's, so both directions are handled here.
 */
class PrayerTileLayout(
    private val context: Context,
    private val language: AppLanguage,
    private val screen: DeviceParameters,
) {
    private val system = Resources.getSystem().configuration
    private val rightToLeft = language == AppLanguage.ARABIC
    private val mirrorRows = rightToLeft != (system.layoutDirection == View.LAYOUT_DIRECTION_RTL)

    /**
     * The system writes a ticking text's digits in the watch's language. On a watch whose own
     * digits are not Western, the prayer's hour is shown in place of the countdown.
     */
    private val canCountDown = DecimalFormatSymbols.getInstance(system.locales[0]).zeroDigit == '0'

    fun prayers(moment: PrayerMoment, city: City, now: Instant, tap: Clickable): LayoutElement {
        val next = moment.next
        val clock = next.clockText(city.zone)
        val rows = moment.day.chunked(3)
        val content = Column.Builder()
            .addContent(text(context.nameOf(next.stop), 15f, AnisColors.Gold, bold = true))
            .addContent(timeLeft(moment, now, clock))
            .addContent(space(3f))
            .addContent(progress(moment, now))
            .addContent(space(7f))
        rows.forEach { row ->
            content.addContent(row(row.map { cell(it, moment, city) }))
            content.addContent(space(3f))
        }
        content.addContent(text(city.nameIn(language), 12f, AnisColors.Bronze, maxWidth = screen.screenWidthDp * 0.45f))
        return root(content.build(), tap, "${context.nameOf(next.stop)} $clock")
    }

    fun message(@StringRes message: Int, tap: Clickable): LayoutElement {
        val content = Column.Builder()
            .addContent(text(context.getString(R.string.prayer_times), 16f, AnisColors.Gold, bold = true))
            .addContent(space(10f))
            .addContent(button(text(context.getString(message), 14f, AnisColors.Ivory)))
            .build()
        return root(content, tap, context.getString(message))
    }

    /** Only looks like a button: the whole tile takes the tap. */
    private fun button(label: LayoutElement): LayoutElement = Box.Builder()
        .setModifiers(
            Modifiers.Builder()
                .setPadding(Padding.Builder().setStart(dp(18f)).setEnd(dp(18f)).setTop(dp(9f)).setBottom(dp(9f)).build())
                .setBackground(
                    Background.Builder()
                        .setColor(argb(AnisColors.InkHigh.toArgb()))
                        .setCorner(Corner.Builder().setRadius(dp(22f)).build())
                        .build(),
                )
                .build(),
        )
        .addContent(label)
        .build()

    private fun root(content: LayoutElement, tap: Clickable, description: String): LayoutElement = Box.Builder()
        .setWidth(expand())
        .setHeight(expand())
        .setModifiers(
            Modifiers.Builder()
                .setClickable(tap)
                .setSemantics(Semantics.Builder().setContentDescription(description).build())
                .setBackground(Background.Builder().setColor(argb(AnisColors.Black.toArgb())).build())
                .build(),
        )
        .addContent(content)
        .build()

    /** Ticks by itself where the system can; elsewhere it is as fresh as the last update. */
    private fun timeLeft(moment: PrayerMoment, now: Instant, clock: String): LayoutElement {
        val value = StringProp.Builder(
            if (canCountDown) timeLeftText(maxOf(now, moment.previous.at), moment.next.at) else clock,
        )
        if (canCountDown) value.setDynamicValue(countdownTo(moment.next.at))
        return Text.Builder()
            .setText(value.build())
            .setLayoutConstraintsForDynamicText(StringLayoutConstraint.Builder("00:00").build())
            .setFontStyle(font(32f, AnisColors.Ivory, bold = true))
            .build()
    }

    private fun countdownTo(next: Instant): DynamicString {
        // 59 seconds more, so a started minute counts whole, as on the watch face.
        val left = DynamicInstant.platformTimeWithSecondsPrecision()
            .durationUntil(DynamicInstant.withSecondsPrecision(next.plusSeconds(59)))
        val twoDigits = DynamicInt32.IntFormatter.Builder().setMinIntegerDigits(2).build()
        return left.toIntHours().format()
            .concat(DynamicString.constant(":"))
            .concat(left.minutesPart.format(twoDigits))
    }

    /** Fills from the side the language starts at. */
    private fun progress(moment: PrayerMoment, now: Instant): LayoutElement {
        val width = screen.screenWidthDp * 0.5f
        val side = if (rightToLeft) HORIZONTAL_ALIGN_RIGHT else HORIZONTAL_ALIGN_LEFT
        val whole = Duration.between(moment.previous.at, moment.next.at).seconds.coerceAtLeast(1)
        val filled = DpProp.Builder(moment.progressAt(now) * width)
            .setDynamicValue(
                DynamicInstant.withSecondsPrecision(moment.previous.at)
                    .durationUntil(DynamicInstant.platformTimeWithSecondsPrecision())
                    .toIntSeconds()
                    .asFloat()
                    .times(width / whole),
            )
            .build()
        return Box.Builder()
            .setWidth(dp(width))
            .setHeight(dp(BAR_HEIGHT))
            .setHorizontalAlignment(side)
            .setModifiers(Modifiers.Builder().setBackground(bar(AnisColors.InkHigh)).build())
            .addContent(
                Spacer.Builder()
                    .setWidth(filled)
                    .setLayoutConstraintsForDynamicWidth(
                        HorizontalLayoutConstraint.Builder(width).setHorizontalAlignment(side).build(),
                    )
                    .setHeight(dp(BAR_HEIGHT))
                    .setModifiers(Modifiers.Builder().setBackground(bar(AnisColors.Gold)).build())
                    .build(),
            )
            .build()
    }

    private fun bar(color: Color) = Background.Builder()
        .setColor(argb(color.toArgb()))
        .setCorner(Corner.Builder().setRadius(dp(BAR_HEIGHT / 2)).build())
        .build()

    private fun cell(time: PrayerTime, moment: PrayerMoment, city: City): LayoutElement {
        val isNext = time == moment.next
        val passed = moment.isPassed(time)
        val name = if (isNext) AnisColors.Gold else if (passed) AnisColors.DimText else AnisColors.Parchment
        val hour = if (isNext) AnisColors.Gold else if (passed) AnisColors.DimText else AnisColors.Ivory
        val content = Column.Builder()
            .addContent(text(context.nameOf(time.stop), 12f, name, bold = isNext))
            .addContent(text(time.clockText(city.zone), 14f, hour, bold = true))
            .build()
        return Box.Builder().setWidth(dp(screen.screenWidthDp * 0.27f)).addContent(content).build()
    }

    private fun row(cells: List<LayoutElement>): LayoutElement {
        val row = Row.Builder()
        (if (mirrorRows) cells.reversed() else cells).forEach(row::addContent)
        return row.build()
    }

    private fun space(height: Float) = Spacer.Builder().setHeight(dp(height)).build()

    private fun text(
        value: String,
        size: Float,
        color: Color,
        bold: Boolean = false,
        maxWidth: Float? = null,
    ): LayoutElement {
        val text = Text.Builder()
            .setText(value)
            .setMaxLines(1)
            .setOverflow(TEXT_OVERFLOW_ELLIPSIZE)
            .setFontStyle(font(size, color, bold))
            .build()
        // A box, so a long name is cut before the round edge cuts it.
        return if (maxWidth == null) text else Box.Builder().setWidth(dp(maxWidth)).addContent(text).build()
    }

    /** Follows the watch's font size up to a point: past it six times no longer fit the round screen. */
    @OptIn(ProtoLayoutExperimental::class) // The library marks setSize so, though it is as old as tiles.
    private fun font(size: Float, color: Color, bold: Boolean): FontStyle {
        val scale = screen.fontScale.takeIf { it > 0f } ?: 1f
        return FontStyle.Builder()
            .setSize(sp(size * minOf(scale, MAX_FONT_SCALE) / scale))
            .setColor(argb(color.toArgb()))
            .setWeight(if (bold) FONT_WEIGHT_BOLD else FONT_WEIGHT_MEDIUM)
            .build()
    }

    private companion object {
        const val BAR_HEIGHT = 5f
        const val MAX_FONT_SCALE = 1.06f
    }
}
