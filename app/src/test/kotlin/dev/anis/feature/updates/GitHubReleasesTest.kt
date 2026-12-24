package dev.anis.feature.updates

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import dev.anis.feature.updates.data.parseRelease
import dev.anis.feature.updates.domain.AppRelease
import dev.anis.feature.updates.domain.AppVersion
import org.junit.jupiter.api.Test
import java.io.IOException

class GitHubReleasesTest {

    @Test
    fun `takes the APK and not the bundle`() {
        val body = """
            {"tag_name":"v0.3.0","draft":false,"assets":[
              {"name":"anis-0.3.0.aab","size":9,"browser_download_url":"https://example.org/a.aab","digest":"sha256:aa"},
              {"name":"anis-0.3.0.apk","size":7,"browser_download_url":"https://example.org/a.apk","digest":"sha256:bb"}
            ]}
        """.trimIndent()
        assertThat(parseRelease(body))
            .isEqualTo(AppRelease(AppVersion("0.3.0"), "https://example.org/a.apk", 7, "bb"))
    }

    @Test
    fun `a release without an APK is no update`() {
        assertThat(parseRelease("""{"tag_name":"v0.3.0","assets":[]}""")).isNull()
    }

    @Test
    fun `an answer that is not a release is an IOException`() {
        assertFailure { parseRelease("not json") }.isInstanceOf(IOException::class)
    }
}
