package dev.anis.core.presentation.ornament

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test

class RingFillTest {

    @Test
    fun `counts up to the target fill one bead each`() {
        assertThat(RingFill.of(count = 2, target = 3)).isEqualTo(RingFill(filled = 2, of = 3, complete = false))
    }

    @Test
    fun `the target fills the ring and completes it`() {
        assertThat(RingFill.of(count = 3, target = 3)).isEqualTo(RingFill(filled = 3, of = 3, complete = true))
    }

    @Test
    fun `a new round starts again from empty`() {
        assertThat(RingFill.of(count = 34, target = 33)).isEqualTo(RingFill(filled = 1, of = 33, complete = false))
        assertThat(RingFill.of(count = 66, target = 33)).isEqualTo(RingFill(filled = 33, of = 33, complete = true))
    }

    @Test
    fun `nothing counted is an empty ring, not a full one`() {
        assertThat(RingFill.of(count = 0, target = 33)).isEqualTo(RingFill(filled = 0, of = 33, complete = false))
    }

    @Test
    fun `without a target the ring turns in rounds of 33 and never completes`() {
        assertThat(RingFill.of(count = 70, target = 0)).isEqualTo(RingFill(filled = 4, of = ENDLESS_ROUND, complete = false))
    }

    @Test
    fun `beads up to 40, a thread above`() {
        assertThat(RingFill.of(count = 0, target = 33).usesBeads).isTrue()
        assertThat(RingFill.of(count = 0, target = 40).usesBeads).isTrue()
        assertThat(RingFill.of(count = 0, target = 100).usesBeads).isFalse()
    }
}
