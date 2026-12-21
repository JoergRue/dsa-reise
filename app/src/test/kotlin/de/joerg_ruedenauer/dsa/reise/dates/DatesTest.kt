package de.joerg_ruedenauer.dsa.reise.dates

import de.joerg_ruedenauer.dsa.reise.events.Holidays
import de.joerg_ruedenauer.dsa.reise.readGolden
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Vergleicht Datumsrechnung, Wochentage, Mondphasen und Feiertage mit Referenzdaten aus der
 * ursprünglichen Java-Implementierung (alle Tage ausgewählter Jahre, siehe Test-Ressourcen).
 */
class DatesTest {

    private val golden = readGolden("dates_golden.txt.gz")
    private val days = golden.filter { it[0].toIntOrNull() != null }

    private fun Date.text() = "$day.$month.$year"

    private fun DateCalc.text() = "$day,$month,$monthString,$year,$isValid,$formattedDate"

    @Test
    fun goldenDataCoversWholeYears() {
        assertEquals(18, golden.count { it[0] == "DEC" })
        assertEquals(18 * 365, days.size)
    }

    @Test
    fun weekDaysAndMoonPhasesMatchOriginal() {
        for (row in days) {
            val date = Date(row[0].toInt(), row[1].toInt(), row[2].toInt())
            val where = date.text()
            assertEquals(where, row[3].toInt(), Weeks.getWeekDay(date))
            assertEquals(where, row[4], Weeks.getWeekDayString(date))
            assertEquals(where, row[5].toInt(), Weeks.getMoonIndex(date))
            assertEquals(where, row[6], Weeks.getMoonPhase(date))
        }
    }

    @Test
    fun holidaysMatchOriginal() {
        for (row in days) {
            val date = Date(row[0].toInt(), row[1].toInt(), row[2].toInt())
            assertEquals(date.text(), row[7], Holidays.getHolidays(date).joinToString(";"))
        }
    }

    @Test
    fun formattedDatesMatchOriginal() {
        val calcs = DateCalc.Calculations.entries
        for (row in days) {
            val date = Date(row[0].toInt(), row[1].toInt(), row[2].toInt())
            calcs.forEachIndexed { i, calc ->
                assertEquals("${date.text()} $calc", row[8 + i], DateCalc.formatDate(date, calc))
            }
        }
    }

    @Test
    fun inputCalculationsAndParsingMatchOriginal() {
        val base = 8 + DateCalc.Calculations.entries.size
        for (row in days) {
            val date = Date(row[0].toInt(), row[1].toInt(), row[2].toInt())
            DateCalc.InputCalculations.entries.forEachIndexed { i, input ->
                val where = "${date.text()} $input"
                val calc = DateCalc.createDateCalc(input, date)
                assertEquals(where, row[base + 2 * i], calc.text())
                val back = DateCalc.parseDate(input, calc.day, calc.month, calc.year)
                assertEquals(where, row[base + 2 * i + 1], back?.text() ?: "null")
            }
        }
    }

    @Test
    fun incAndDecCrossYearBoundaries() {
        for (row in golden.filter { it[0] == "DEC" }) {
            val year = row[3].toInt() + 1
            val date = Date(1, 1, year)
            date.dec()
            assertEquals("${row[1]}.${row[2]}.${row[3]}", date.text())
            date.inc()
            assertEquals("1.1.$year", date.text())
        }
    }

    @Test
    fun invalidInputsMatchOriginal() {
        for (row in golden.filter { it[0] == "P" }) {
            val input = DateCalc.InputCalculations.valueOf(row[1])
            val result = DateCalc.parseDate(input, row[2].toInt(), row[3].toInt(), row[4].toInt())
            assertEquals(row.joinToString("|"), row[5], result?.text() ?: "null")
        }
    }

    @Test
    fun titlesMatchOriginal() {
        for (row in golden.filter { it[0] == "TITLE" }) {
            assertEquals(row[2], DateCalc.getTitle(DateCalc.Calculations.valueOf(row[1])))
        }
    }

    @Test
    fun copyIsIndependent() {
        val date = Date(30, 12, 1034)
        val copy = date.copy()
        date.inc()
        assertEquals("30.12.1034", copy.text())
        assertNotNull(DateCalc.parseDate(DateCalc.InputCalculations.BF, 5, 13, 1034))
        assertNull(DateCalc.parseDate(DateCalc.InputCalculations.BF, 6, 13, 1034))
    }
}
