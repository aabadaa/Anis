package dev.anis.feature.settings.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.domain.Settings
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.anisSwitchColors
import dev.anis.core.presentation.ornament.EmblemKind
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.ornament.StarDivider
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.localizedNumber
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoot(
    onOpenPinchSensitivity: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val settings by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(state = settings, onAction = viewModel::onAction, onOpenPinchSensitivity = onOpenPinchSensitivity)
}

@Composable
fun SettingsScreen(
    state: Settings,
    onAction: (SettingsAction) -> Unit,
    onOpenPinchSensitivity: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                OrnateHeader(stringResource(R.string.settings), emblem = EmblemKind.STAR_GEAR)
            }
            item {
                SwitchButton(
                    checked = state.haptics,
                    onCheckedChange = { onAction(SettingsAction.OnHapticsChange(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = anisSwitchColors(),
                    label = { Text(stringResource(R.string.haptics)) },
                )
            }
            item {
                SwitchButton(
                    checked = state.autoAdvance,
                    onCheckedChange = { onAction(SettingsAction.OnAutoAdvanceChange(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = anisSwitchColors(),
                    label = { Text(stringResource(R.string.auto_advance)) },
                )
            }
            item {
                SwitchButton(
                    checked = state.singlePinch,
                    onCheckedChange = { onAction(SettingsAction.OnSinglePinchChange(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = anisSwitchColors(),
                    label = { Text(stringResource(R.string.single_pinch)) },
                    secondaryLabel = { Text(stringResource(R.string.single_pinch_detail)) },
                )
            }
            item {
                AnisCard(
                    onClick = onOpenPinchSensitivity,
                    label = { Text(stringResource(R.string.pinch_sensitivity)) },
                    secondaryLabel = {
                        Text(stringResource(R.string.pinch_sensitivity_value, localizedNumber(state.pinchSensitivity)))
                    },
                )
            }
            listOf(R.string.input_help, R.string.pinch_help).forEach { text ->
                item { Note(stringResource(text)) }
            }
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                    StarDivider()
                }
            }
            listOf(R.string.credits, R.string.fonts_credit).forEach { text ->
                item { Note(stringResource(text)) }
            }
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = AnisColors.Parchment,
        textAlign = TextAlign.Center,
    )
}
