package dev.anis.feature.adhkar.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import dev.anis.R
import dev.anis.core.presentation.ornament.EmblemKind
import dev.anis.core.presentation.theme.AnisColors
import dev.anis.core.presentation.theme.BeadTint
import dev.anis.core.presentation.theme.BeadTints
import dev.anis.feature.adhkar.domain.Session

/** The stone of the session's misbaha: amber for the morning, lapis for the evening. */
val Session.beadTint: BeadTint
    get() = when (this) {
        Session.MORNING -> BeadTints.Amber
        Session.EVENING -> BeadTints.Lapis
    }

/** The session's accent, for its progress ring on the home screen: gold, or lapis in the evening. */
val Session.accent: Color
    get() = when (this) {
        Session.MORNING -> AnisColors.Gold
        Session.EVENING -> AnisColors.Lapis
    }

/** The session's emblem: the shamsa for the morning, the crescent for the evening. */
val Session.emblem: EmblemKind
    get() = when (this) {
        Session.MORNING -> EmblemKind.SHAMSA
        Session.EVENING -> EmblemKind.CRESCENT
    }

/** The line under تقبّل الله when the session is complete. */
@StringRes
fun Session.doneSubtitleRes(): Int = when (this) {
    Session.MORNING -> R.string.done_subtitle_morning
    Session.EVENING -> R.string.done_subtitle_evening
}
