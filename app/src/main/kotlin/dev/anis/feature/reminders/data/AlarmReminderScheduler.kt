package dev.anis.feature.reminders.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import dev.anis.feature.reminders.domain.Reminder
import dev.anis.feature.reminders.domain.ReminderScheduler
import dev.anis.feature.reminders.domain.ReminderSettings
import dev.anis.feature.reminders.domain.ReminderTimes
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * One AlarmManager alarm per reminder, allowed to fire while the watch sleeps. With the
 * "Alarms and reminders" access the alarm is exact; without it Android may deliver it up to an
 * hour late, so the Reminders screen offers to open that setting. When an alarm fires,
 * [ReminderReceiver] posts the reminder and calls [schedule] again for the next one.
 */
class AlarmReminderScheduler(
    private val context: Context,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : ReminderScheduler {

    private val alarms = context.getSystemService(AlarmManager::class.java)

    override fun schedule(settings: ReminderSettings) {
        val now = now()
        set(Reminder.MORNING, settings.morning) { ReminderTimes.nextDaily(now, settings.morningTime) }
        set(Reminder.EVENING, settings.evening) { ReminderTimes.nextDaily(now, settings.eveningTime) }
        set(Reminder.RANDOM, settings.random) { ReminderTimes.nextRandom(now, settings) }
    }

    companion object {
        /** True when Anis may set exact alarms (always below Android 12). */
        fun canBeExact(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }

    private fun set(reminder: Reminder, on: Boolean, next: () -> LocalDateTime) {
        val intent = ReminderReceiver.fireIntent(context, reminder)
        val pending = PendingIntent.getBroadcast(
            context,
            reminder.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (on) {
            val at = next().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            if (canBeExact(context)) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            } else {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            }
        } else {
            alarms.cancel(pending)
        }
    }
}
