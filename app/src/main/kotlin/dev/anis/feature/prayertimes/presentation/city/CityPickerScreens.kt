package dev.anis.feature.prayertimes.presentation.city

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ObserveAsEvents
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun CountryRoot(onPicked: (countryCode: String) -> Unit, viewModel: CityPickerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PickerList(
        title = stringResource(R.string.prayer_choose_country),
        items = state.countries,
        isChosen = { it.code == state.currentCity?.country },
        name = { it.name },
        onClick = { onPicked(it.code) },
    )
}

@Composable
fun CityRoot(onDone: () -> Unit, viewModel: CityPickerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            CityPickerEvent.Done -> onDone()
        }
    }
    PickerList(
        title = stringResource(R.string.prayer_choose_city),
        items = state.cities,
        isChosen = { it.name == state.currentCity?.name && it.country == state.currentCity?.country },
        name = { it.nameIn(state.language) },
        onClick = { viewModel.onCityClick(it) },
    )
}

@Composable
private fun <T : Any> PickerList(
    title: String,
    items: List<T>,
    isChosen: (T) -> Boolean,
    name: (T) -> String,
    onClick: (T) -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { OrnateHeader(title) }
            items(items) { item ->
                val chosen = isChosen(item)
                AnisCard(
                    onClick = { onClick(item) },
                    modifier = Modifier.fillMaxWidth(),
                    chosen = chosen,
                    frame = if (chosen) AnisColors.GoldFrameStrong else AnisColors.GoldFrameSoft,
                    label = { Text(name(item), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
    }
}
