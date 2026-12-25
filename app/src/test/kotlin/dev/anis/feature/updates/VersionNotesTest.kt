package dev.anis.feature.updates

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import dev.anis.core.domain.AppLanguage
import dev.anis.feature.updates.data.parseNotes
import dev.anis.feature.updates.domain.AppVersion
import dev.anis.feature.updates.domain.VersionNotes
import dev.anis.feature.updates.domain.between
import org.junit.jupiter.api.Test
import java.io.IOException

class VersionNotesTest {

    @Test
    fun `keeps the versions after the installed one up to the latest, newest first`() {
        val all = listOf("0.4.0", "0.10.0", "0.3.0", "0.5.0", "0.11.0").map { VersionNotes(AppVersion(it), listOf(it)) }
        assertThat(all.between(AppVersion("0.3.0"), AppVersion("0.10.0")).map { it.version.name })
            .isEqualTo(listOf("0.10.0", "0.5.0", "0.4.0"))
    }

    @Test
    fun `reads the lines in the app's language`() {
        val body = """{"0.4.0":{"ar":["مواقيت الصلاة"],"en":["Prayer times"]}}"""
        assertThat(parseNotes(body, AppLanguage.ARABIC))
            .isEqualTo(listOf(VersionNotes(AppVersion("0.4.0"), listOf("مواقيت الصلاة"))))
        assertThat(parseNotes(body, AppLanguage.ENGLISH))
            .isEqualTo(listOf(VersionNotes(AppVersion("0.4.0"), listOf("Prayer times"))))
    }

    @Test
    fun `an answer that is not the notes is an IOException`() {
        assertFailure { parseNotes("404: Not Found", AppLanguage.ENGLISH) }.isInstanceOf(IOException::class)
    }
}
