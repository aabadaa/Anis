package dev.anis.feature.adhkar.presentation

import androidx.annotation.StringRes
import dev.anis.R
import dev.anis.feature.adhkar.domain.Session

@StringRes
fun Session.titleRes(): Int = when (this) {
    Session.MORNING -> R.string.morning
    Session.EVENING -> R.string.evening
}
