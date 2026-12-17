package dev.anis.feature.reminders.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import dev.anis.R
import dev.anis.core.presentation.AnisCard
import dev.anis.core.presentation.anisSwitchColors
import dev.anis.core.presentation.ornament.OrnateHeader
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.feature.reminders.data.AlarmReminderScheduler
import dev.anis.feature.reminders.domain.Reminder
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.feature.reminders.domain.ReminderTimeField
import org.koin.androidx.compose.koinViewModel

@Composable
fun RemindersRoot(
    onPickTime: (ReminderTimeField) -> Unit,
    onPickCount: () -> Unit,
    viewModel: RemindersViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    fun allowed() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    var canNotify by remember { mutableStateOf(allowed()) }
    var exact by remember { mutableStateOf(AlarmReminderScheduler.canBeExact(context)) }
    // The person may allow notifications or alarms in the watch's settings and come back.
    LifecycleResumeEffect(Unit) {
        canNotify = allowed()
        exact = AlarmReminderScheduler.canBeExact(context)
        onPauseOrDispose { }
    }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        canNotify = it
    }
    RemindersScreen(
        state = state,
        canNotify = canNotify,
        exact = exact,
        onAllowExact = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                )
            }
        },
        onAction = { action ->
            viewModel.onAction(action)
            if (action is RemindersAction.OnToggle && action.on && !canNotify &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ) {
                askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onPickTime = onPickTime,
        onPickCount = onPickCount,
    )
}

@Composable
fun RemindersScreen(
    state: ReminderSettings,
    canNotify: Boolean,
    exact: Boolean,
    onAllowExact: () -> Unit,
    onAction: (RemindersAction) -> Unit,
    onPickTime: (ReminderTimeField) -> Unit,
    onPickCount: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    val timeText = rememberTimeText()
    val times = pluralStringResource(R.plurals.reminder_times, state.randomPerDay, state.randomPerDay)

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { OrnateHeader(stringResource(R.string.reminders)) }
            if (state.anyOn && !canNotify) {
                item { Note(stringResource(R.string.reminder_blocked), AnisColors.Coral) }
            }
            if ((state.morning || state.evening) && !exact) {
                item {
                    AnisCard(
                        onClick = onAllowExact,
                        frame = AnisColors.GoldFrameStrong,
                        label = { Text(stringResource(R.string.reminder_exact)) },
                        secondaryLabel = { Text(stringResource(R.string.reminder_exact_detail)) },
                    )
                }
            }
            item {
                ReminderSwitch(
                    checked = state.morning,
                    label = stringResource(R.string.morning),
                    detail = timeText(state.morningTime),
                    onChange = { onAction(RemindersAction.OnToggle(Reminder.MORNING, it)) },
                )
            }
            if (state.morning) {
                item { SettingCard(stringResource(R.string.reminder_time), timeText(state.morningTime)) { onPickTime(ReminderTimeField.MORNING) } }
            }
            item {
                ReminderSwitch(
                    checked = state.evening,
                    label = stringResource(R.string.evening),
                    detail = timeText(state.eveningTime),
                    onChange = { onAction(RemindersAction.OnToggle(Reminder.EVENING, it)) },
                )
            }
            if (state.evening) {
                item { SettingCard(stringResource(R.string.reminder_time), timeText(state.eveningTime)) { onPickTime(ReminderTimeField.EVENING) } }
            }
            item {
                ReminderSwitch(
                    checked = state.random,
                    label = stringResource(R.string.reminder_random),
                    detail = stringResource(
                        R.string.reminder_random_detail,
                        times,
                        timeText(state.randomFrom),
                        timeText(state.randomTo),
                    ),
                    onChange = { onAction(RemindersAction.OnToggle(Reminder.RANDOM, it)) },
                )
            }
            if (state.random) {
                item { SettingCard(stringResource(R.string.reminder_how_many), times, onPickCount) }
                item { SettingCard(stringResource(R.string.reminder_from), timeText(state.randomFrom)) { onPickTime(ReminderTimeField.RANDOM_FROM) } }
                item { SettingCard(stringResource(R.string.reminder_to), timeText(state.randomTo)) { onPickTime(ReminderTimeField.RANDOM_TO) } }
            }
            item { Note(stringResource(R.string.reminder_note), AnisColors.Parchment) }
        }
    }
}

@Composable
private fun ReminderSwitch(checked: Boolean, label: String, detail: String, onChange: (Boolean) -> Unit) {
    SwitchButton(
        checked = checked,
        onCheckedChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        colors = anisSwitchColors(),
        label = { Text(label) },
        secondaryLabel = { Text(if (checked) detail else stringResource(R.string.off)) },
    )
}

/** A setting under a switch: its name small, its value in gold. */
@Composable
private fun SettingCard(label: String, value: String, onClick: () -> Unit) {
    AnisCard(
        onClick = onClick,
        frame = AnisColors.GoldFrameSoft,
        label = { Text(label, style = MaterialTheme.typography.labelSmall, color = AnisColors.Parchment) },
        secondaryLabel = { Text(value, style = MaterialTheme.typography.labelLarge, color = AnisColors.Gold) },
    )
}

@Composable
private fun Note(text: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = color,
        textAlign = TextAlign.Center,
    )
}
