package dev.anis.feature.prayertimes.presentation.times

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.NotoKufiArabic
import dev.anis.core.presentation.theme.currentLocale
import dev.anis.core.presentation.theme.goldFrame
import dev.anis.feature.prayertimes.domain.PrayerStop
import dev.anis.feature.prayertimes.presentation.nameRes
import dev.anis.feature.prayertimes.widget.clockText
import org.koin.androidx.compose.koinViewModel
import java.time.format.TextStyle

@Composable
fun PrayerTimesRoot(
    onOpenSetup: () -> Unit,
    viewModel: PrayerTimesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PrayerTimesScreen(state = state, onOpenSetup = onOpenSetup)
}

/** The six times of the day, after isha those of tomorrow. The next one is framed in gold. */
@Composable
fun PrayerTimesScreen(state: PrayerTimesState, onOpenSetup: () -> Unit) {
    val listState = rememberTransformingLazyColumnState()
    val times = state as? PrayerTimesState.Times
    val subtitle = times?.let {
        val weekday = it.moment.next.date.dayOfWeek.getDisplayName(TextStyle.FULL, currentLocale())
        stringResource(R.string.prayer_day_and_city, weekday, it.cityName)
    }

    // Opens on the next prayer; those before it are a scroll up. Not followed after that, so the list
    // never moves under a finger.
    LaunchedEffect(times != null) {
        val next = times?.run { moment.day.indexOf(moment.next) } ?: return@LaunchedEffect
        if (next > 0) listState.scrollToItem(next + 1) // The header is item 0.
    }

    // A new screen shows the clock for a moment even when it opens scrolled, here on top of a prayer.
    // So it is there only together with the header.
    val headerShown by remember {
        derivedStateOf { listState.layoutInfo.visibleItems.firstOrNull().let { it == null || it.index == 0 } }
    }

    ScreenScaffold(scrollState = listState, timeText = if (headerShown) null else ({})) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { OrnateHeader(stringResource(R.string.prayer_times), subtitle = subtitle) }
            if (times != null) {
                items(times.moment.day, key = { it.stop }) { time ->
                    TimeRow(
                        stop = time.stop,
                        clock = time.clockText(times.zone),
                        isNext = time == times.moment.next,
                        passed = times.moment.isPassed(time),
                    )
                }
            }
            if (state is PrayerTimesState.NoCity) {
                item {
                    Text(
                        text = stringResource(R.string.prayer_no_city_why),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = AnisColors.Parchment,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (state !is PrayerTimesState.Loading) {
                item {
                    AnisCard(
                        onClick = onOpenSetup,
                        modifier = Modifier.padding(top = 4.dp),
                        chosen = state is PrayerTimesState.NoCity,
                        frame = AnisColors.GoldFrameSoft,
                        label = {
                            val label = if (times == null) R.string.prayer_no_city else R.string.prayer_setup
                            Text(stringResource(label), Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeRow(stop: PrayerStop, clock: String, isNext: Boolean, passed: Boolean) {
    val shape = RoundedCornerShape(18.dp)
    val color = if (isNext) AnisColors.Gold else if (passed) AnisColors.DimText else AnisColors.Ivory
    val frame = if (isNext) {
        Modifier.background(AnisColors.GoldContainer, shape).border(goldFrame(AnisColors.GoldFrameStrong), shape)
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .then(frame)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PrayerGlyph(stop, if (passed) AnisColors.DimText else AnisColors.Gold, Modifier.size(18.dp))
        Text(
            text = stringResource(stop.nameRes),
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            style = MaterialTheme.typography.labelLarge,
            color = color,
            maxLines = 1,
        )
        Text(
            text = clock,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = NotoKufiArabic,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
        )
    }
}
