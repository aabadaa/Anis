package dev.anis.core.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class AppLanguageTest {

    @Test
    fun `nothing chosen means Arabic`() {
        assertThat(AppLanguage.fromTag(null)).isEqualTo(AppLanguage.ARABIC)
        assertThat(AppLanguage.fromTag("")).isEqualTo(AppLanguage.ARABIC)
    }

    @Test
    fun `reads stored tags`() {
        assertThat(AppLanguage.fromTag("ar-u-nu-latn")).isEqualTo(AppLanguage.ARABIC)
        assertThat(AppLanguage.fromTag("ar-SA")).isEqualTo(AppLanguage.ARABIC)
        assertThat(AppLanguage.fromTag("en")).isEqualTo(AppLanguage.ENGLISH)
        assertThat(AppLanguage.fromTag("en-US")).isEqualTo(AppLanguage.ENGLISH)
    }

    @Test
    fun `Arabic uses Western digits`() {
        val locale = java.util.Locale.forLanguageTag(AppLanguage.ARABIC.tag)
        assertThat(String.format(locale, "%d", 33)).isEqualTo("33")
    }
}
