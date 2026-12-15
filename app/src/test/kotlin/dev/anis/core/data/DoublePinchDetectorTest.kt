package dev.anis.core.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import org.junit.jupiter.api.Test

class DoublePinchDetectorTest {

    /** Feeds a still wrist (gravity on z, small noise) at 200 Hz with jolts at [joltsAtMs]. */
    private fun run(
        joltsAtMs: List<Long>,
        lengthMs: Long = 2_000,
        jolt: Float = 3f,
        gyro: Float = 0.1f,
    ): List<Long> {
        val detector = DoublePinchDetector()
        val hits = mutableListOf<Long>()
        var t = 0L
        var i = 0
        while (t <= lengthMs) {
            val noise = if (i % 2 == 0) 0.02f else -0.02f
            val spike = if (joltsAtMs.any { it == t }) jolt else 0f
            if (detector.onSample(t, noise, spike, 9.81f, gyro)) hits += t
            t += 5
            i++
        }
        return hits
    }

    @Test
    fun `two jolts 250 ms apart are one double pinch`() {
        assertThat(run(listOf(500, 750))).containsExactly(750L)
    }

    @Test
    fun `a single jolt is not a double pinch`() {
        assertThat(run(listOf(500))).isEmpty()
    }

    @Test
    fun `jolts too far apart are not a double pinch`() {
        assertThat(run(listOf(500, 1_200))).isEmpty()
    }

    @Test
    fun `jolts too close together are one tap`() {
        assertThat(run(listOf(500, 540))).isEmpty()
    }

    @Test
    fun `a third tap right after does not count again`() {
        assertThat(run(listOf(500, 750, 1_000))).containsExactly(750L)
    }

    @Test
    fun `two double pinches count twice`() {
        assertThat(run(listOf(300, 550, 1_400, 1_650))).containsExactly(550L, 1_650L)
    }

    @Test
    fun `jolts while the wrist turns are ignored`() {
        assertThat(run(listOf(500, 750), gyro = 3f)).isEmpty()
    }

    @Test
    fun `small jolts are ignored`() {
        assertThat(run(listOf(500, 750), jolt = 0.5f)).isEmpty()
    }
}
