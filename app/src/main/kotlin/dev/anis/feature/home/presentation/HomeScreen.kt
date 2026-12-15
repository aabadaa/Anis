package dev.anis.feature.home.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.feature.adhkar.domain.Session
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
                ListHeader { Text(stringResource(R.string.app_name)) }
            }
            state.sessions.forEach { progress ->
                item(key = progress.session.name) {
                    Button(
                        onClick = { onAction(HomeAction.OnSessionClick(progress.session)) },
                        modifier = Modifier.fillMaxWidth(),
                        secondaryLabel = {
                            if (progress.loaded) {
                                Text(stringResource(R.string.progress_format, progress.doneCount, progress.adhkar.size))
                            }
                        },
                        label = { Text(stringResource(progress.session.titleRes())) },
                    )
                }
            }
            item(key = "tasbih") {
                Button(
                    onClick = { onAction(HomeAction.OnTasbihClick) },
                    modifier = Modifier.fillMaxWidth(),
                    secondaryLabel = {
                        Text(stringResource(R.string.tasbih_home_format, tasbih.phrase.text, tasbih.count), maxLines = 1)
                    },
                    label = { Text(stringResource(R.string.tasbih)) },
                )
            }
            item(key = "settings") {
                FilledTonalButton(
                    onClick = { onAction(HomeAction.OnSettingsClick) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.settings)) },
                )
            }
        }
    }
}
