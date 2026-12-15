package dev.anis.core.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import org.koin.compose.koinInject

/**
 * Marks a counting screen as in progress: keeps the screen on and, with notification permission,
 * shows the ongoing notification that brings the watch back here after the screen turns off.
 * Asks for the permission once, the first time any counting screen opens.
 */
@Composable
fun CountingSession(
    label: String,
    notifier: OngoingSessionNotifier = koinInject(),
) {
    KeepScreenOn()

    // Bumped when the permission answer comes back, so the notification is posted at once.
    var grants by rememberSaveable { mutableIntStateOf(0) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) grants++
    }
    LaunchedEffect(Unit) {
        if (notifier.shouldAskPermission()) {
            notifier.markPermissionAsked()
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DisposableEffect(label, grants) {
        notifier.show(label)
        onDispose { notifier.hide() }
    }
}
