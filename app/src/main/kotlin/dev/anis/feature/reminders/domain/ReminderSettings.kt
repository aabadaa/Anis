package dev.anis.feature.reminders.domain

import java.time.LocalTime

/** What the person chose on the Reminders screen. Every reminder is off until they turn it on. */
data class ReminderSettings(
    val morning: Boolean = false,
    val morningTime: LocalTime = LocalTime.of(6, 30),
    val evening: Boolean = false,
    val eveningTime: LocalTime = LocalTime.of(17, 0),
    val random: Boolean = false,
    val randomPerDay: Int = DEFAULT_PER_DAY,
    val randomFrom: LocalTime = LocalTime.of(9, 0),
    val randomTo: LocalTime = LocalTime.of(21, 0),
) {
    val anyOn: Boolean get() = morning || evening || random

    companion object {
        const val MIN_PER_DAY = 1
        const val MAX_PER_DAY = 10
        const val DEFAULT_PER_DAY = 3
    }
}

/** The three kinds of reminder; each has its own alarm. */
enum class Reminder { MORNING, EVENING, RANDOM }

/** A time the person can set from the Reminders screen. */
enum class ReminderTimeField { MORNING, EVENING, RANDOM_FROM, RANDOM_TO }
