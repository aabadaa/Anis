package dev.anis.feature.home.presentation

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.ornament.AppTitle
import dev.anis.core.presentation.ornament.Emblem
import dev.anis.core.presentation.ornament.EmblemKind
import dev.anis.core.presentation.ornament.RingFill
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.presentation.accent
import dev.anis.feature.adhkar.presentation.emblem
import dev.anis.feature.adhkar.presentation.titleRes
import org.koin.androidx.compose.koinViewModel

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
 * The app's name between two stars, then a card per session with its emblem inside a ring of
 * today's progress, the free tasbih with its current round, and settings.
 */
@Composable
fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {
    val tasbih = state.tasbih
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                AppTitle(stringResource(R.string.app_name))
            }
            state.sessions.forEach { progress ->
                item(key = progress.session.name) {
                    val total = progress.adhkar.size
                    AnisCard(
                        onClick = { onAction(HomeAction.OnSessionClick(progress.session)) },
                        icon = {
                            Emblem(
                                kind = progress.session.emblem,
                                modifier = Modifier.size(28.dp),
                                progress = if (total > 0) progress.doneCount.toFloat() / total else 0f,
                                progressColor = progress.session.accent,
                            )
                        },
                        secondaryLabel = {
                            if (progress.loaded) {
                                Text(
                                    text = stringResource(R.string.progress_format, progress.doneCount, total),
                                    maxLines = 1,
                                )
                            }
                        },
                        label = { Text(stringResource(progress.session.titleRes()), maxLines = 1) },
                    )
                }
            }
            item(key = "tasbih") {
                val round = RingFill.of(tasbih.count, tasbih.target)
                AnisCard(
                    onClick = { onAction(HomeAction.OnTasbihClick) },
                    icon = {
                        Emblem(
                            kind = EmblemKind.MISBAHA,
                            modifier = Modifier.size(28.dp),
                            progress = if (tasbih.target > 0) round.filled.toFloat() / round.of else 0f,
                            progressColor = AnisColors.Emerald,
                        )
                    },
                    secondaryLabel = {
                        Text(stringResource(R.string.tasbih_home_format, tasbih.phrase.text, tasbih.count), maxLines = 1)
                    },
                    label = { Text(stringResource(R.string.tasbih), maxLines = 1) },
                )
            }
            item(key = "settings") {
                AnisCard(
                    onClick = { onAction(HomeAction.OnSettingsClick) },
                    frame = AnisColors.GoldFrameSoft,
                    icon = { Emblem(EmblemKind.STAR_GEAR, Modifier.size(24.dp)) },
                    label = { Text(stringResource(R.string.settings), maxLines = 1) },
                )
            }
        }
    }
}
