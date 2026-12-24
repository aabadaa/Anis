package dev.anis.feature.updates

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThan
import dev.anis.feature.updates.domain.AppVersion
import org.junit.jupiter.api.Test

class AppVersionTest {

    @Test
    fun `compares by number, not by letter`() {
        assertThat(AppVersion("0.10.0")).isGreaterThan(AppVersion("0.9.1"))
        assertThat(AppVersion("0.3.0")).isLessThan(AppVersion("0.4.0"))
        assertThat(AppVersion("1.0").compareTo(AppVersion("1.0.0"))).isEqualTo(0)
    }

    @Test
    fun `reads a tag and leaves out a suffix`() {
        assertThat(AppVersion.ofTag("v0.4.0")).isEqualTo(AppVersion("0.4.0"))
        assertThat(AppVersion("0.0.0-dev.12")).isLessThan(AppVersion("0.1.0"))
    }
}
