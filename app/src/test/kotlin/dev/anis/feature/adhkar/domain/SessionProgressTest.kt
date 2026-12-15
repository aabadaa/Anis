package dev.anis.feature.adhkar.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import dev.anis.testing.dhikr
import org.junit.jupiter.api.Test

class SessionProgressTest {

    private val adhkar = listOf(dhikr(1, 1), dhikr(2, 3), dhikr(3, 1))

    @Test
    fun `counts done adhkar and finds the first open one`() {
        val progress = SessionProgress(Session.MORNING, adhkar, mapOf(1 to 1, 2 to 1))
        assertThat(progress.doneCount).isEqualTo(1)
        assertThat(progress.firstOpenIndex).isEqualTo(1)
        assertThat(progress.started).isTrue()
        assertThat(progress.isComplete).isFalse()
    }

    @Test
    fun `first open index is 0 when all are done`() {
        val progress = SessionProgress(Session.MORNING, adhkar, mapOf(1 to 1, 2 to 3, 3 to 1))
        assertThat(progress.isComplete).isTrue()
        assertThat(progress.firstOpenIndex).isEqualTo(0)
    }

    @Test
    fun `a session holds its period and both`() {
        val all = listOf(dhikr(1, 1, Period.MORNING), dhikr(2, 1, Period.EVENING), dhikr(3, 1, Period.BOTH))
        assertThat(all.filter(Session.MORNING::includes).map { it.id }).isEqualTo(listOf(1, 3))
        assertThat(all.filter(Session.EVENING::includes).map { it.id }).isEqualTo(listOf(2, 3))
    }
}
