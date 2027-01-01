package dev.anis.feature.adhkar.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import dev.anis.feature.adhkar.domain.Dhikr
import dev.anis.feature.adhkar.domain.Period
import dev.anis.feature.adhkar.domain.Session
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import java.io.File

/** Checks the bundled assets/adhkar.json. */
class AdhkarAssetTest {

    private val entries = Json.decodeFromString<List<DhikrDto>>(File("src/main/assets/adhkar.json").readText())
    private val adhkar = entries.mapNotNull { it.toDhikr() }

    private fun session(session: Session): List<Dhikr> = adhkar.sortedBy { it.id }.filter(session::includes)

    @Test
    fun `every entry is readable and has its own id`() {
        assertThat(adhkar).hasSize(entries.size)
        assertThat(adhkar.map { it.id }.distinct()).hasSize(adhkar.size)
    }

    @Test
    fun `ids stay clear of the first list so its saved counts do not carry over`() {
        assertThat(adhkar.minOf { it.id }).isGreaterThan(34)
    }

    @Test
    fun `the evening is the morning list with the same counts`() {
        assertThat(session(Session.MORNING)).hasSize(43)
        assertThat(session(Session.EVENING).map { it.count }).isEqualTo(session(Session.MORNING).map { it.count })
    }

    @Test
    fun `the morning starts with istighfar three times and ends with ten salawat`() {
        val counts = session(Session.MORNING).map { it.count }
        assertThat(counts.take(5)).containsExactly(3, 1, 10, 7, 8)
        assertThat(counts.last()).isEqualTo(10)
    }

    @Test
    fun `evening wording does not speak of this morning or this day`() {
        val evening = adhkar.filter { it.period == Period.EVENING }.joinToString("\n") { it.text }
        listOf("أَصْبَحْتُ", "أَصْبَحَ ", "هَذَا الْيَوْمِ", "هَذَا النَّهَارِ", "النُّشُورُ").forEach { word ->
            assertThat(evening).doesNotContain(word)
        }
    }
}
