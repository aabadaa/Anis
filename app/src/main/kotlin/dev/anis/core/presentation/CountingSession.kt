package dev.anis.core.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.anisGoldButtonColors
import org.koin.compose.koinInject

/**
 * Wraps a counting screen: keeps the screen on, dims it after a few quiet seconds ([DimWhenIdle])
 * and, with notification permission, shows the ongoing notification that brings the watch back
 * here after the screen turns off.
 * The first time any counting screen opens, it first explains why and then asks once.
 */
@Composable
fun CountingSession(
    label: String,
    notifier: OngoingSessionNotifier = koinInject(),
    content: @Composable () -> Unit,
) {
    KeepScreenOn()

    // Bumped when the permission answer comes back, so the notification is posted at once.
    var grants by rememberSaveable { mutableIntStateOf(0) }
    var explaining by remember { mutableStateOf(notifier.shouldAskPermission()) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) grants++
    }

    DisposableEffect(label, grants) {
        notifier.show(label)
        onDispose { notifier.hide() }
    }

    if (explaining) {
        NotificationRationale(
            onAllow = {
                notifier.markPermissionAsked()
                explaining = false
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            onNotNow = {
                notifier.markPermissionAsked()
                explaining = false
            },
        )
    } else {
        DimWhenIdle(content = content)
    }
}

/** Why Anis wants notifications, shown once before the system prompt. */
@Composable
private fun NotificationRationale(onAllow: () -> Unit, onNotNow: () -> Unit) {
    val listState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { OrnateHeader(stringResource(R.string.ongoing_why_title)) }
            item {
                Text(
                    text = stringResource(R.string.ongoing_why_text),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = AnisColors.Ivory,
                    textAlign = TextAlign.Center,
                )
            }
            item {
                Button(
                    onClick = onAllow,
                    modifier = Modifier.fillMaxWidth(),
                    colors = anisGoldButtonColors(),
                    label = {
                        Text(stringResource(R.string.ongoing_allow), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    },
                )
            }
            item {
                AnisCard(
                    onClick = onNotNow,
                    frame = AnisColors.GoldFrameSoft,
                    label = {
                        Text(stringResource(R.string.ongoing_not_now), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    },
                )
            }
        }
    }
}
