package dev.anis.feature.updates.data

import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dev.anis.R
import dev.anis.core.data.SystemLanguageRepository
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.navigation.AppLink

/** Says that a new version is out, in the app's language. Tapping it opens the Updates screen. */
class UpdateNotifier(context: Context) {

    private val appContext = context.applicationContext
    private val manager = NotificationManagerCompat.from(appContext)

    fun canNotify(): Boolean = manager.areNotificationsEnabled()

    fun show(version: AppVersion) {
        val context = SystemLanguageRepository.localized(appContext)
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.updates))
                .build(),
        )
        val open = PendingIntent.getActivity(
            appContext,
            REQUEST,
            AppLink.updates(appContext),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ongoing)
            .setContentTitle(context.getString(R.string.update_available, version.name))
            .setContentText(context.getString(R.string.update_notification_text))
            .setContentIntent(open)
            .addAction(0, context.getString(R.string.update_install), open)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(ID, notification)
        } catch (_: SecurityException) {
            // The permission was taken away between the check and the post.
        }
    }

    private companion object {
        const val CHANNEL_ID = "updates"
        const val ID = 401
        const val REQUEST = 401
    }
}
