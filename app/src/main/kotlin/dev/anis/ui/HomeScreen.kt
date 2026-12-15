package dev.anis.ui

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
import dev.anis.AdhkarViewModel
import dev.anis.R
import dev.anis.data.Session

@Composable
fun HomeScreen(
    viewModel: AdhkarViewModel,
    onOpenSession: (Session) -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val morning by viewModel.progress(Session.MORNING).collectAsStateWithLifecycle()
    val evening by viewModel.progress(Session.EVENING).collectAsStateWithLifecycle()
    val tasbih by viewModel.tasbih.collectAsStateWithLifecycle()
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader { Text(stringResource(R.string.app_name)) }
            }
            listOf(morning, evening).forEach { progress ->
                item(key = progress.session.name) {
                    Button(
                        onClick = { onOpenSession(progress.session) },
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
                    onClick = onOpenTasbih,
                    modifier = Modifier.fillMaxWidth(),
                    secondaryLabel = {
                        Text(stringResource(R.string.tasbih_home_format, tasbih.phrase.text, tasbih.count), maxLines = 1)
                    },
                    label = { Text(stringResource(R.string.tasbih)) },
                )
            }
            item(key = "settings") {
                FilledTonalButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.settings)) },
                )
            }
        }
    }
}
