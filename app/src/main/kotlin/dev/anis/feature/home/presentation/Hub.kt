package dev.anis.feature.home.presentation

import dev.anis.core.presentation.ornament.RingFill
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.domain.SessionProgress

/** The three circles of the home hub, in bezel order: a clockwise step brings the next one in. */
enum class HubCircle { TASBIH, MORNING, EVENING }

/** Where a circle sits: big in the middle, or small at the bottom right or bottom left. */
enum class HubSlot { CENTER, RIGHT, LEFT }

/**
 * The slot of [circle] while [focus] is in the middle: the one after [focus] waits at the bottom
 * right, the one after that at the bottom left, so a clockwise step moves the right one in.
 */
fun slotOf(circle: HubCircle, focus: HubCircle): HubSlot {
    val n = HubCircle.entries.size
    return HubSlot.entries[(circle.ordinal - focus.ordinal + n) % n]
}

/** The circle [steps] bezel steps away from [focus]; positive is clockwise. */
fun HubCircle.turned(steps: Int): HubCircle {
    val n = HubCircle.entries.size
    return HubCircle.entries[((ordinal + steps) % n + n) % n]
}

/** How full [circle]'s arc is, 0 to 1: the tasbih's current round, or a session's done adhkar. */
fun HomeState.progressOf(circle: HubCircle): Float = when (circle) {
    HubCircle.TASBIH -> {
        val round = RingFill.of(tasbih.count, tasbih.target)
        if (round.of > 0) round.filled.toFloat() / round.of else 0f
    }
    HubCircle.MORNING -> sessionOf(Session.MORNING).fraction()
    HubCircle.EVENING -> sessionOf(Session.EVENING).fraction()
}

/** True when [circle] is a session whose adhkar are all done today. */
fun HomeState.isDone(circle: HubCircle): Boolean = when (circle) {
    HubCircle.TASBIH -> false
    HubCircle.MORNING -> sessionOf(Session.MORNING).isComplete
    HubCircle.EVENING -> sessionOf(Session.EVENING).isComplete
}

/** True when both the morning and evening adhkar are done today. */
val HomeState.allDone: Boolean get() = isDone(HubCircle.MORNING) && isDone(HubCircle.EVENING)

fun HomeState.sessionOf(session: Session): SessionProgress =
    sessions.firstOrNull { it.session == session } ?: SessionProgress(session)

private fun SessionProgress.fraction(): Float =
    if (adhkar.isEmpty()) 0f else doneCount.toFloat() / adhkar.size
