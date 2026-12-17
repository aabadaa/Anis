package dev.anis.feature.reminders.presentation.count

sealed interface RandomCountEvent {
    data object Saved : RandomCountEvent
}
