package dev.anis.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import dev.anis.AdhkarViewModel
import dev.anis.R

@Composable
fun SettingsScreen(viewModel: AdhkarViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(R.string.settings)) }
            }
            item {
                SwitchButton(
                    checked = settings.haptics,
                    onCheckedChange = viewModel::setHaptics,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.haptics)) },
                )
            }
            item {
                SwitchButton(
                    checked = settings.autoAdvance,
                    onCheckedChange = viewModel::setAutoAdvance,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auto_advance)) },
                )
            }
            listOf(R.string.input_help, R.string.pinch_help, R.string.credits).forEach { text ->
                item {
                    Text(
                        text = stringResource(text),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
