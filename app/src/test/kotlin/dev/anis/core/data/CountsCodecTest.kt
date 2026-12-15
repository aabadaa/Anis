package dev.anis.core.data

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class CountsCodecTest {

    @Test
    fun `round trips counts in the 0_1 format`() {
        val text = CountsCodec.encode(mapOf(1 to 3, 7 to 33))
        assertThat(text).isEqualTo("1:3,7:33")
        assertThat(CountsCodec.decode(text)).isEqualTo(mapOf(1 to 3, 7 to 33))
    }

    @Test
    fun `drops zero counts unless asked to keep them`() {
        assertThat(CountsCodec.encode(mapOf(1 to 0, 2 to 5))).isEqualTo("2:5")
        assertThat(CountsCodec.encode(mapOf(1 to 0), keepZero = true)).isEqualTo("1:0")
    }

    @Test
    fun `ignores missing and broken text`() {
        assertThat(CountsCodec.decode(null)).isEmpty()
        assertThat(CountsCodec.decode("")).isEmpty()
        assertThat(CountsCodec.decode("x:1,2:y,3:4")).isEqualTo(mapOf(3 to 4))
    }
}
