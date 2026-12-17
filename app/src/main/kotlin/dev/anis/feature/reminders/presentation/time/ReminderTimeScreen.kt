package dev.anis.feature.reminders.presentation.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.wear.compose.material3.TimePicker
import org.koin.androidx.compose.koinViewModel
import java.time.LocalTime

/** The Wear OS time picker, in the watch's 12 or 24 hour format. */
@Composable
fun ReminderTimeRoot(
    onDone: () -> Unit,
    viewModel: ReminderTimeViewModel = koinViewModel(),
) {
    var initial by remember { mutableStateOf<LocalTime?>(null) }
    LaunchedEffect(Unit) { initial = viewModel.current() }
    val time = initial ?: return
    TimePicker(
        initialTime = time,
        onTimePicked = { viewModel.onPicked(it, onDone) },
    )
}
