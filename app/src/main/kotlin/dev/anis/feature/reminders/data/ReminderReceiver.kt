package dev.anis.feature.reminders.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.anis.feature.adhkar.domain.ObserveSessionProgress
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.reminders.domain.Reminder
import dev.anis.feature.reminders.domain.ReminderRepository
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.tasbih.domain.TasbihPhrases
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Receives the reminder alarms, and sets the alarms again after a reboot, an app update, a
 * change of time or time zone (alarms do not survive those) or of the exact-alarm access.
 */
class ReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val repository: ReminderRepository by inject()
    private val scheduler: ReminderScheduler by inject()
    private val notifier: ReminderNotifier by inject()
    private val observeProgress: ObserveSessionProgress by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val result = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = repository.settings.first()
                when (intent.getStringExtra(EXTRA_REMINDER)?.let(Reminder::valueOf)) {
                    Reminder.MORNING -> if (settings.morning) remindOf(Session.MORNING)
                    Reminder.EVENING -> if (settings.evening) remindOf(Session.EVENING)
                    Reminder.RANDOM -> if (settings.random) notifier.showDhikr(TasbihPhrases.all.random())
                    null -> Unit
                }
                scheduler.schedule(settings)
            } finally {
                result.finish()
            }
        }
    }

    /** No reminder for a session already finished today. */
    private suspend fun remindOf(session: Session) {
        if (!observeProgress(session).first().isComplete) notifier.showSession(session)
    }

    companion object {
        private const val ACTION_FIRE = "dev.anis.action.REMINDER"
        private const val EXTRA_REMINDER = "reminder"

        fun fireIntent(context: Context, reminder: Reminder): Intent =
            Intent(context, ReminderReceiver::class.java)
                .setAction(ACTION_FIRE)
                .putExtra(EXTRA_REMINDER, reminder.name)
    }
}
