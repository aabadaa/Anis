package dev.anis.feature.adhkar.presentation

import androidx.lifecycle.SavedStateHandle
import dev.anis.feature.adhkar.domain.Session

/** Nav argument names shared by the nav host and the adhkar ViewModels. */
object AdhkarNavArgs {
    const val SESSION = "session"
    const val INDEX = "index"
}

/** The session named in the nav arguments, or morning if missing. */
fun SavedStateHandle.session(): Session =
    get<String>(AdhkarNavArgs.SESSION)?.let { name -> Session.entries.firstOrNull { it.name == name } }
        ?: Session.MORNING
