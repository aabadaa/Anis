package dev.anis.feature.prayertimes.data

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isNull
import dev.anis.feature.prayertimes.Damascus
import dev.anis.feature.prayertimes.domain.nearestTo
import org.junit.jupiter.api.Test
import java.io.File
import java.time.ZoneId

/** Runs on the asset that ships. Gradle runs unit tests in the module's folder. */
class CitiesTest {

    private val cities = File("src/main/assets/cities.tsv").useLines { parseCities(it) }

    @Test
    fun `the bundled list has Damascus with its place and time zone`() {
        assertThat(cities.size).isGreaterThan(5_000)
        assertThat(cities.first { it.country == "SY" && it.name == "Damascus" }).isEqualTo(Damascus.copy(longitude = 36.2913))
    }

    @Test
    fun `a position takes the nearest city's name and zone but keeps its own coordinates`() {
        val near = cities.nearestTo(33.52, 36.28)!!
        assertThat(near).isEqualTo(Damascus.copy(latitude = 33.52, longitude = 36.28))
    }

    @Test
    fun `nearest works across the date line`() {
        // Just east of the line, 200 km from Fiji and a whole turn away by longitude.
        assertThat(cities.nearestTo(-17.8, -179.9)!!.zone).isEqualTo(ZoneId.of("Pacific/Fiji"))
    }

    @Test
    fun `a saved city reads back, and a damaged one asks again`() {
        assertThat(CityDto.decode(CityDto.encode(Damascus))).isEqualTo(Damascus)
        assertThat(CityDto.decode("{\"name\":")).isNull()
    }
}
