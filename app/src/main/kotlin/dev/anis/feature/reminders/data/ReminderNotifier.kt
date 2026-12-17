package dev.anis.feature.reminders.data

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dev.anis.R
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.tasbih.domain.TasbihPhrase
import dev.anis.navigation.AppLink

/** Posts the reminder notifications, in the app's language. */
class ReminderNotifier(context: Context) {

    private val appContext = context.applicationContext
    private val manager = NotificationManagerCompat.from(appContext)

    fun showSession(session: Session) {
        val context = localized()
        val title = context.getString(if (session == Session.MORNING) R.string.morning else R.string.evening)
        val text = context.getString(
            if (session == Session.MORNING) R.string.reminder_morning_text else R.string.reminder_evening_text,
        )
        val open = pending(AppLink.session(appContext, session), session.ordinal + 1)
        post(
            id = if (session == Session.MORNING) ID_MORNING else ID_EVENING,
            builder = builder(context)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(open)
                .addAction(0, context.getString(R.string.start), open),
        )
    }

    fun showDhikr(phrase: TasbihPhrase) {
        val context = localized()
        val open = pending(AppLink.tasbih(appContext, phrase.id), REQUEST_TASBIH + phrase.id)
        post(
            id = ID_RANDOM,
            builder = builder(context)
                .setContentTitle(phrase.text)
                .setContentText(context.getString(R.string.reminder_dhikr_title))
                .setContentIntent(open)
                .addAction(0, context.getString(R.string.reminder_count_it), open),
        )
    }

    private fun builder(context: Context): NotificationCompat.Builder {
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName(context.getString(R.string.reminders))
                .build(),
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ongoing)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
    }

    private fun post(id: Int, builder: NotificationCompat.Builder) {
        val allowed = ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!allowed) return
        try {
            manager.notify(id, builder.build())
        } catch (_: SecurityException) {
            // The permission was taken away between the check and the post.
        }
    }

    private fun pending(intent: Intent, request: Int): PendingIntent =
        PendingIntent.getActivity(appContext, request, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun localized(): Context = SystemLanguageRepository.localized(appContext)

    private companion object {
        const val CHANNEL_ID = "reminders"
        const val ID_MORNING = 101
        const val ID_EVENING = 102
        const val ID_RANDOM = 103
        const val REQUEST_TASBIH = 100
    }
}
