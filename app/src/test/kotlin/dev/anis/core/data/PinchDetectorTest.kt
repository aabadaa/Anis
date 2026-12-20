package dev.anis.core.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class PinchDetectorTest {

    /**
     * Feeds a still wrist (gravity on z, small noise) at 200 Hz with jolts at [joltsAtMs], and
     * returns when each pinch happened: the detector reports it [PinchDetector.LOOK_AHEAD_MS] later.
     */
    private fun run(
        joltsAtMs: List<Long>,
        lengthMs: Long = 2_400,
        jolt: Float = 3f,
        gyro: Float = 0.1f,
        config: PinchDetector.Config = PinchDetector.config(single = false, sensitivity = 5),
        gyroAt: (Long) -> Float = { gyro },
    ): List<Long> {
        val detector = PinchDetector(config)
        val hits = mutableListOf<Long>()
        var t = 0L
        var i = 0
        while (t <= lengthMs) {
            val noise = if (i % 2 == 0) 0.02f else -0.02f
            val spike = if (joltsAtMs.any { it == t }) jolt else 0f
            if (detector.onSample(t, noise, spike, 9.81f, gyroAt(t))) hits += t - PinchDetector.LOOK_AHEAD_MS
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
        assertThat(run(listOf(500, 750), gyro = 3.5f)).isEmpty()
    }

    @Test
    fun `two double pinches close together both count`() {
        assertThat(run(listOf(300, 550, 1_000, 1_250))).containsExactly(550L, 1_250L)
    }

    @Test
    fun `the small wrist turn of a pinch does not hide the next pinch`() {
        val pinchTurn: (Long) -> Float = { t -> if (t in 560..600) 2.6f else 0.1f }
        assertThat(run(listOf(300, 550, 1_000, 1_250), gyroAt = pinchTurn)).containsExactly(550L, 1_250L)
    }

    @Test
    fun `jolts just after the wrist turns are ignored`() {
        val turning: (Long) -> Float = { t -> if (t in 300..450) 5f else 0.1f }
        assertThat(run(listOf(600, 850), gyroAt = turning)).isEmpty()
    }

    @Test
    fun `a tap before a turn does not pair with one after it`() {
        val turning: (Long) -> Float = { t -> if (t in 300..350) 5f else 0.1f }
        assertThat(run(listOf(250, 700), gyroAt = turning)).isEmpty()
    }

    @Test
    fun `pinches count again once the wrist has settled`() {
        val turning: (Long) -> Float = { t -> if (t in 300..450) 5f else 0.1f }
        assertThat(run(listOf(1_000, 1_250), gyroAt = turning)).containsExactly(1_250L)
    }

    @Test
    fun `small jolts are ignored`() {
        assertThat(run(listOf(500, 750), jolt = 0.5f)).isEmpty()
    }

    private fun single(joltsAtMs: List<Long>, jolt: Float = 6f, gyro: Float = 0.1f) =
        run(joltsAtMs, jolt = jolt, gyro = gyro, config = PinchDetector.config(single = true, sensitivity = 5))

    @Test
    fun `single mode counts each pinch once`() {
        assertThat(single(listOf(300, 1_100))).containsExactly(300L, 1_100L)
    }

    @Test
    fun `single mode ignores the release jolt right after a pinch`() {
        assertThat(single(listOf(300, 550))).containsExactly(300L)
    }

    @Test
    fun `single mode counts two quick pinches`() {
        assertThat(single(listOf(300, 750))).containsExactly(300L, 750L)
    }

    @Test
    fun `single mode accepts the wrist turn a pinch causes`() {
        assertThat(single(listOf(300), gyro = 2.5f)).containsExactly(300L)
    }

    @Test
    fun `single mode ignores taps during arm movement`() {
        assertThat(single(listOf(300), gyro = 5f)).isEmpty()
    }

    @Test
    fun `single mode ignores weak jolts`() {
        assertThat(single(listOf(300), jolt = 2f)).isEmpty()
    }

    @Test
    fun `higher sensitivity counts lighter single pinches`() {
        val light = 2.5f
        assertThat(run(listOf(300), jolt = light, config = PinchDetector.config(single = true, sensitivity = 9)))
            .containsExactly(300L)
        assertThat(run(listOf(300), jolt = light, config = PinchDetector.config(single = true, sensitivity = 1)))
            .isEmpty()
    }

    @Test
    fun `a light pinch counts at sensitivity 6`() {
        assertThat(run(listOf(300), jolt = 2.3f, config = PinchDetector.config(single = true, sensitivity = 6)))
            .containsExactly(300L)
    }

    @Test
    fun `a knock is not a pinch`() {
        assertThat(single(listOf(300), jolt = 80f)).isEmpty()
    }

    @Test
    fun `a blunt jolt while the arm moves is not a pinch`() {
        // Arm movement: the wrist shakes for 120 ms around the jolt while turning at 3.5 rad/s.
        val detector = PinchDetector(PinchDetector.config(single = true, sensitivity = 6))
        var hits = 0
        var t = 0L
        while (t <= 1_500) {
            val shake = if (t in 440..560) (if ((t / 5) % 2 == 0L) 1.5f else -1.5f) else 0f
            val gyro = if (t in 300..700) 3.5f else 0.1f
            if (detector.onSample(t, shake, 0f, 9.81f, gyro)) hits++
            t += 5
        }
        assertThat(hits).isEqualTo(0)
    }

    @Test
    fun `a jolt among others of the same size is not a pinch`() {
        // Footsteps or a shaking wrist: no single jolt stands out.
        assertThat(single(listOf(200, 300, 400, 500, 600), jolt = 3f)).isEmpty()
    }
}
