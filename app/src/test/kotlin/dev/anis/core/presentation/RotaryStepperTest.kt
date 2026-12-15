package dev.anis.core.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class RotaryStepperTest {

    @Test
    fun `one step per threshold in each direction`() {
        val stepper = RotaryStepper(threshold = 48f)
        assertThat(stepper.step(30f)).isEqualTo(0)
        assertThat(stepper.step(20f)).isEqualTo(1)
        assertThat(stepper.step(-48f)).isEqualTo(-1)
    }

    @Test
    fun `a change of direction drops the part step`() {
        val stepper = RotaryStepper(threshold = 48f)
        assertThat(stepper.step(40f)).isEqualTo(0)
        assertThat(stepper.step(-40f)).isEqualTo(0)
        assertThat(stepper.step(-8f)).isEqualTo(-1)
    }
}
