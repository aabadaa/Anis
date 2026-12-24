package dev.anis.feature.updates.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.LinearProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.KeepScreenOn
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.localizedNumber
import org.koin.androidx.compose.koinViewModel

@Composable
fun UpdateRoot(viewModel: UpdateViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(UpdateAction.OnResume)
        onPauseOrDispose { }
    }
    // A watch that sleeps drops the download.
    if (state.step is UpdateStep.Downloading || state.step == UpdateStep.Installing) KeepScreenOn()
    UpdateScreen(
        state = state,
        onAction = viewModel::onAction,
        onAllow = { if (!context.openInstallPermission()) viewModel.onAction(UpdateAction.OnNoPermissionScreen) },
    )
}

@Composable
fun UpdateScreen(
    state: UpdateState,
    onAction: (UpdateAction) -> Unit,
    onAllow: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                OrnateHeader(
                    title = stringResource(R.string.updates),
                    subtitle = stringResource(R.string.update_installed, state.installed.name),
                )
            }
            when (val step = state.step) {
                UpdateStep.Checking -> item { Note(stringResource(R.string.update_checking)) }
                UpdateStep.UpToDate -> {
                    item { Note(stringResource(R.string.update_none)) }
                    item { CheckCard(onAction) }
                }
                UpdateStep.CheckFailed -> {
                    item { Note(stringResource(R.string.update_check_failed), failed = true) }
                    item { CheckCard(onAction) }
                }
                is UpdateStep.Available -> {
                    item { InstallCard(step.version.name, onAction) }
                    item { Note(stringResource(R.string.update_keeps_data)) }
                }
                is UpdateStep.NeedsPermission -> {
                    item { Note(stringResource(R.string.update_permission_text)) }
                    item {
                        AnisCard(onClick = onAllow, chosen = true, label = { Text(stringResource(R.string.update_allow)) })
                    }
                }
                is UpdateStep.Downloading -> {
                    item {
                        Note(stringResource(R.string.update_downloading, localizedNumber((step.progress * 100).toInt())))
                    }
                    item {
                        // The indicator keeps its first lambda, so that one has to read a state.
                        val progress by rememberUpdatedState(step.progress)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        )
                    }
                }
                UpdateStep.Installing -> item { Note(stringResource(R.string.update_installing)) }
                is UpdateStep.InstallFailed -> {
                    item { Note(stringResource(R.string.update_install_failed), failed = true) }
                    item { InstallCard(step.version.name, onAction) }
                }
            }
        }
    }
}

@Composable
private fun CheckCard(onAction: (UpdateAction) -> Unit) {
    AnisCard(onClick = { onAction(UpdateAction.OnCheck) }, label = { Text(stringResource(R.string.update_check)) })
}

@Composable
private fun InstallCard(version: String, onAction: (UpdateAction) -> Unit) {
    AnisCard(
        onClick = { onAction(UpdateAction.OnInstall) },
        chosen = true,
        label = { Text(stringResource(R.string.update_install)) },
        secondaryLabel = { Text(stringResource(R.string.update_available, version)) },
    )
}

@Composable
private fun Note(text: String, failed: Boolean = false) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = if (failed) AnisColors.Coral else AnisColors.Parchment,
        textAlign = TextAlign.Center,
    )
}

/** Opens "Install unknown apps" for Anis. False when this watch has no such screen. */
private fun Context.openInstallPermission(): Boolean = try {
    startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:$packageName".toUri()))
    true
} catch (_: ActivityNotFoundException) {
    false
}
