package dev.anis.feature.home.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import dev.anis.feature.adhkar.domain.Session
import dev.anis.feature.adhkar.domain.SessionProgress
import dev.anis.feature.tasbih.domain.TasbihState
import dev.anis.testing.dhikr
import org.junit.jupiter.api.Test

class HubTest {

    @Test
    fun `the tasbih starts in the middle with morning on the right and evening on the left`() {
        assertThat(slotOf(HubCircle.TASBIH, HubCircle.TASBIH)).isEqualTo(HubSlot.CENTER)
        assertThat(slotOf(HubCircle.MORNING, HubCircle.TASBIH)).isEqualTo(HubSlot.RIGHT)
        assertThat(slotOf(HubCircle.EVENING, HubCircle.TASBIH)).isEqualTo(HubSlot.LEFT)
    }

    @Test
    fun `a clockwise step brings the right circle to the middle`() {
        val focus = HubCircle.TASBIH.turned(1)
        assertThat(focus).isEqualTo(HubCircle.MORNING)
        assertThat(slotOf(HubCircle.MORNING, focus)).isEqualTo(HubSlot.CENTER)
        assertThat(slotOf(HubCircle.EVENING, focus)).isEqualTo(HubSlot.RIGHT)
        assertThat(slotOf(HubCircle.TASBIH, focus)).isEqualTo(HubSlot.LEFT)
    }

    @Test
    fun `steps wrap round both ways`() {
        assertThat(HubCircle.EVENING.turned(1)).isEqualTo(HubCircle.TASBIH)
        assertThat(HubCircle.TASBIH.turned(-1)).isEqualTo(HubCircle.EVENING)
        assertThat(HubCircle.MORNING.turned(-4)).isEqualTo(HubCircle.TASBIH)
    }

    @Test
    fun `progress is the tasbih round and each session's done adhkar`() {
        val morning = SessionProgress(Session.MORNING, listOf(dhikr(1, 1), dhikr(2, 1), dhikr(3, 1), dhikr(4, 3)), mapOf(1 to 1))
        val state = HomeState(
            sessions = listOf(morning, SessionProgress(Session.EVENING)),
            tasbih = TasbihState(phraseId = 0, counts = mapOf(0 to 44)),
        )
        assertThat(state.progressOf(HubCircle.MORNING)).isEqualTo(0.25f)
        assertThat(state.progressOf(HubCircle.EVENING)).isEqualTo(0f)
        assertThat(state.progressOf(HubCircle.TASBIH)).isEqualTo(11f / 33f)
    }

    @Test
    fun `a session is done once every dhikr reached its target`() {
        val adhkar = listOf(dhikr(1, 1), dhikr(2, 3))
        val state = HomeState(
            sessions = listOf(
                SessionProgress(Session.MORNING, adhkar, mapOf(1 to 1, 2 to 3)),
                SessionProgress(Session.EVENING, adhkar, mapOf(1 to 1)),
            ),
        )
        assertThat(state.isDone(HubCircle.MORNING)).isTrue()
        assertThat(state.isDone(HubCircle.EVENING)).isFalse()
        assertThat(state.isDone(HubCircle.TASBIH)).isFalse()
        assertThat(state.allDone).isFalse()
    }
}
