package dev.anis.feature.prayertimes.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Refreshes the prayer widgets at every prayer, and after a restart, an update or a clock change. */
class PrayerTimesReceiver : BroadcastReceiver(), KoinComponent {

    private val widgets: SystemPrayerWidgets by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) widgets.refreshAgainSoon()
        val result = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                widgets.refresh()
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        private const val ACTION_REFRESH = "dev.anis.action.PRAYER_REFRESH"

        fun refreshIntent(context: Context): Intent =
            Intent(context, PrayerTimesReceiver::class.java).setAction(ACTION_REFRESH)
    }
}
