package de.joerg_ruedenauer.dsa.reise.weather

import de.joerg_ruedenauer.dsa.reise.FakePreferences
import de.joerg_ruedenauer.dsa.reise.readGolden
import de.joerg_ruedenauer.dsa.util.Dice
import dsa.suite.reise.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Random

/**
 * Vergleicht beide Wetterregelwerke mit Referenzdaten der ursprünglichen Java-Implementierung:
 * gleiche Würfelfolge (java.util.Random mit festem Startwert) → gleiches Wetter, gleiche
 * Wetterwechsel und gleiche gespeicherte Schlüssel.
 */
class WeatherTest {

    private val golden = readGolden("weather_golden.txt.gz")

    private val imageNames: Map<Int, String> =
        R.drawable::class.java.fields.associate { it.getInt(null) to it.name }

    private fun img(id: Int) = if (id == -1) "-1" else imageNames[id] ?: "?$id"

    private fun Weather.text() = listOf(
        description, img(imgId), maxTemp.toString(), minTemp.toString(),
        windDesc, additionalLabel, additionalDesc, img(Climate.getImageId(this, -1)),
    ).joinToString("|")

    private fun fields(row: List<String>, from: Int) = row.subList(from, from + 8).joinToString("|")

    @After
    fun resetDice() {
        Dice.source = { kotlin.random.Random.nextInt(it) }
    }

    @Test
    fun zonesMatchOriginal() {
        for (row in golden.filter { it[0] == "Z" }) {
            Climate.setRules(Climate.Rules.valueOf(row[1]))
            assertEquals(row[2].toInt(), Climate.getDefaultZone())
            assertEquals(row[3], Climate.getZoneTitles().joinToString(";"))
        }
    }

    @Test
    fun rolledWeatherAndChangesMatchOriginal() {
        val rows = golden.filter { it[0] != "Z" }
        var i = 0
        while (i < rows.size) {
            val start = rows[i]
            check(start[0] == "R")
            val rules = Climate.Rules.valueOf(start[1])
            val zone = start[2].toInt()
            val month = start[3].toInt()
            val where = "$rules/$zone/$month"
            Climate.setRules(rules)
            val random = Random(1000L * rules.ordinal + 20L * zone + month)
            Dice.source = { random.nextInt(it) }

            var weather = Climate.rollWeather(zone, month)
            assertEquals(where, fields(start, 4), weather.text())

            val saved = rows[i + 1]
            val prefs = FakePreferences()
            weather.save(prefs.edit(), "_P")
            val keys = prefs.values.entries.joinToString(";") { (key, value) ->
                if ("IMG" in key) "$key=${img(value as Int)}" else "$key=${value!!.javaClass.simpleName}:$value"
            }
            assertEquals("$where gespeichert", saved[4], keys)
            assertEquals("$where geladen", fields(saved, 5), Weather.load(prefs, "_P").text())

            for (day in 0 until 15) {
                val row = rows[i + 2 + day]
                val next = Climate.changeWeather(weather, zone, month)
                assertEquals("$where Tag $day unverändert", row[5].toBoolean(), next === weather)
                assertEquals("$where Tag $day", fields(row, 6), next.text())
                weather = next
            }
            i += 17
        }
        assertEquals(rows.size, i)
    }
}
