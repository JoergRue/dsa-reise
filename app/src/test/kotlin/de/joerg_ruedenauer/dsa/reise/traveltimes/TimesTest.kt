package de.joerg_ruedenauer.dsa.reise.traveltimes

import de.joerg_ruedenauer.dsa.reise.readGolden
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Vergleicht [Times] mit einer Referenztabelle, die aus der ursprünglichen Java-Implementierung
 * erzeugt wurde (alle Fortbewegungsarten, Gelände 0–11, Wege 0–8, Wetter 0–9).
 */
class TimesTest {

    private val golden: List<List<String>> = readGolden("times_golden.txt.gz")

    private fun times(mode: String, terrain: String = "0", way: String = "0", weather: String = "0") = Times().apply {
        travelMode = Times.TravelMode.valueOf(mode)
        this.terrain = terrain.toInt()
        this.way = way.toInt()
        this.weather = weather.toInt()
    }

    @Test
    fun goldenTableIsComplete() {
        assertEquals(7 * 12 * 9 * 10, golden.count { it[0] == "M" })
    }

    @Test
    fun terrainsAndLabelsMatchOriginal() {
        golden.filter { it[0] == "T" }.forEach { (_, mode, terrains, wayLabel, weatherLabel) ->
            val t = times(mode)
            assertEquals(mode, terrains, t.terrains.joinToString(";"))
            assertEquals(mode, wayLabel, t.wayLabel)
            assertEquals(mode, weatherLabel, t.weatherLabel)
        }
    }

    @Test
    fun waysMatchOriginal() {
        golden.filter { it[0] == "W" }.forEach { (_, mode, terrain, ways) ->
            assertEquals("$mode/$terrain", ways, times(mode, terrain).ways.joinToString(";"))
        }
    }

    @Test
    fun weatherChoicesMatchOriginal() {
        golden.filter { it[0] == "C" }.forEach { (_, mode, terrain, way, choices) ->
            assertEquals("$mode/$terrain/$way", choices, times(mode, terrain, way).weatherChoices.joinToString(";"))
        }
    }

    @Test
    fun milesPerDayMatchOriginal() {
        golden.filter { it[0] == "M" }.forEach { row ->
            val (_, mode, terrain, way, weather) = row
            val expected = row[5].toDouble()
            // exakter Vergleich: dieselben Rechenoperationen wie im Original
            assertEquals("$mode/$terrain/$way/$weather", expected, times(mode, terrain, way, weather).milesPerDay, 0.0)
        }
    }

    @Test
    fun calcTimeForWayDividesByMilesPerDay() {
        val t = times("Fussmarsch") // Straße, gepflastert, trocken: 33 Meilen am Tag
        assertEquals(2.0, t.calcTimeForWay(66), 1e-9)
        assertTrue(times("Schiff", "1", "2").milesPerDay > times("Schiff", "1", "0").milesPerDay)
    }
}
