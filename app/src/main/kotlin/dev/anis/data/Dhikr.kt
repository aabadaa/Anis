package dev.anis.data

import kotlinx.serialization.Serializable

/** When a dhikr is said. BOTH is said in the morning and in the evening. */
@Serializable
enum class Period { MORNING, EVENING, BOTH }

/** The two sessions the user can open. */
enum class Session(val period: Period) {
    MORNING(Period.MORNING),
    EVENING(Period.EVENING);

    fun includes(dhikr: Dhikr): Boolean = dhikr.period == Period.BOTH || dhikr.period == period
}

@Serializable
data class Dhikr(
    val id: Int,
    val text: String,
    val count: Int,
    val period: Period,
    val virtue: String = "",
    val translation: String = "",
)
