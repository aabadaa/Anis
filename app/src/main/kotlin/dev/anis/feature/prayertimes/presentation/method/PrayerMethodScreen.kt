package dev.anis.feature.prayertimes.presentation.method

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.feature.prayertimes.domain.PrayerMethod
import dev.anis.feature.prayertimes.domain.PrayerSettings
import dev.anis.feature.prayertimes.presentation.nameRes
import dev.anis.feature.prayertimes.presentation.setup.PrayerSetupAction
import dev.anis.feature.prayertimes.presentation.setup.PrayerSetupViewModel

/** Shares the setup screen's [viewModel], so the choice is saved even though this screen closes at once. */
@Composable
fun PrayerMethodRoot(onDone: () -> Unit, viewModel: PrayerSetupViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PrayerMethodScreen(
        settings = state.settings,
        onChoose = {
            viewModel.onAction(PrayerSetupAction.OnMethodChange(it))
            onDone()
        },
    )
}

/** Automatic first, with the method the city's country gives, then every method. */
@Composable
fun PrayerMethodScreen(settings: PrayerSettings, onChoose: (PrayerMethod?) -> Unit) {
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { OrnateHeader(stringResource(R.string.prayer_method)) }
            items(listOf(null) + PrayerMethod.entries) { method ->
                val chosen = method == settings.chosenMethod
                AnisCard(
                    onClick = { onChoose(method) },
                    chosen = chosen,
                    frame = if (chosen) AnisColors.GoldFrameStrong else AnisColors.GoldFrameSoft,
                    label = {
                        val name = stringResource((method ?: settings.automaticMethod).nameRes)
                        Text(if (method == null) stringResource(R.string.prayer_method_automatic, name) else name)
                    },
                )
            }
        }
    }
}
