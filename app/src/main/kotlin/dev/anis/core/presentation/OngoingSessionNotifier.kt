package dev.anis.core.presentation

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status
import dev.anis.MainActivity
import dev.anis.R

/**
 * Shows a quiet ongoing notification, marked as a Wear OS Ongoing Activity, while a counting
 * screen is open. With it the watch comes back to Anis, not the watch face, after the screen
 * turns off; it also gives an ongoing indicator to reopen the counter from.
 */
class OngoingSessionNotifier(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)
    private val prefs = context.getSharedPreferences("ongoing_session", Context.MODE_PRIVATE)

    /** True only before the first permission request, so the person is asked once ever. */
    fun shouldAskPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !canNotify() && !prefs.getBoolean(KEY_ASKED, false)

    fun markPermissionAsked() {
        prefs.edit().putBoolean(KEY_ASKED, true).apply()
    }

    fun canNotify(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Shows or updates the notification for [label], such as "Morning adhkar". */
    fun show(label: String) {
        if (!canNotify()) return
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(context.getString(R.string.ongoing_channel))
                .build(),
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ongoing)
            .setContentTitle(label)
            .setContentText(context.getString(R.string.ongoing_text))
            .setContentIntent(openApp)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setSilent(true)
        OngoingActivity.Builder(context, NOTIFICATION_ID, builder)
            .setStaticIcon(R.drawable.ic_ongoing)
            .setTouchIntent(openApp)
            .setStatus(Status.forPart(Status.TextPart(label)))
            .build()
            .apply(context)
        try {
            manager.notify(NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
            // The permission was taken away between the check and the post.
        }
    }

    fun hide() {
        manager.cancel(NOTIFICATION_ID)
    }

    private companion object {
        const val CHANNEL_ID = "counting"
        const val NOTIFICATION_ID = 1
        const val KEY_ASKED = "permission_asked"
    }
}
