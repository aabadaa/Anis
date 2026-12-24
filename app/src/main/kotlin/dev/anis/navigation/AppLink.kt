package dev.anis.navigation

import android.content.Context
import android.content.Intent
import dev.anis.MainActivity
import dev.anis.feature.adhkar.domain.Session

/** Intents that open Anis on a given screen, as reminder notifications do. */
object AppLink {

    sealed interface Target {
        data class OpenSession(val session: Session) : Target
        data class OpenTasbih(val phraseId: Int) : Target
        data object OpenPrayerTimes : Target

        /** The setup over the prayer times, for a widget that has no city yet. */
        data object OpenPrayerSetup : Target
        data object OpenUpdates : Target
    }

    private const val EXTRA_UPDATES = "dev.anis.extra.UPDATES"
    private const val EXTRA_SESSION = "dev.anis.extra.SESSION"
    private const val EXTRA_PHRASE = "dev.anis.extra.PHRASE"
    private const val EXTRA_PRAYER = "dev.anis.extra.PRAYER"
    private const val PRAYER_TIMES = "times"
    private const val PRAYER_SETUP = "setup"

    fun session(context: Context, session: Session): Intent = start(context).putExtra(EXTRA_SESSION, session.name)

    fun tasbih(context: Context, phraseId: Int): Intent = start(context).putExtra(EXTRA_PHRASE, phraseId)

    fun prayerTimes(context: Context): Intent = start(context).putExtra(EXTRA_PRAYER, PRAYER_TIMES)

    fun prayerSetup(context: Context): Intent = start(context).putExtra(EXTRA_PRAYER, PRAYER_SETUP)

    fun updates(context: Context): Intent = start(context).putExtra(EXTRA_UPDATES, true)

    fun read(intent: Intent?): Target? {
        if (intent == null) return null
        intent.getStringExtra(EXTRA_SESSION)?.let { name ->
            return Session.entries.firstOrNull { it.name == name }?.let(Target::OpenSession)
        }
        if (intent.hasExtra(EXTRA_PHRASE)) return Target.OpenTasbih(intent.getIntExtra(EXTRA_PHRASE, 0))
        if (intent.hasExtra(EXTRA_UPDATES)) return Target.OpenUpdates
        return when (intent.getStringExtra(EXTRA_PRAYER)) {
            PRAYER_TIMES -> Target.OpenPrayerTimes
            PRAYER_SETUP -> Target.OpenPrayerSetup
            else -> null
        }
    }

    // A fresh task, so the link opens on top of the home screen whatever was open before.
    private fun start(context: Context): Intent = Intent(context, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
}
