package de.joerg_ruedenauer.dsa.reise.traveltimes

import de.joerg_ruedenauer.dsa.reise.events.RandomEvents
import de.joerg_ruedenauer.dsa.util.Dice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TravelTest {

    @After
    fun resetDice() {
        Dice.source = { kotlin.random.Random.nextInt(it) }
    }

    @Test
    fun distanceTablesAreConsistent() {
        Distances.checkData() // wirft bei falscher Größe, Asymmetrie oder Diagonale ≠ 0
        Distances() // prüft beim Erzeugen ebenfalls
    }

    @Test
    fun milesFromTables() {
        val distances = Distances()
        val land = Distances.getPoints(Times.TravelMode.Fussmarsch)
        // Gareth – Punin: 9 Reisetage zu Land à 30 Meilen
        assertEquals(270, distances.getMiles(Times.TravelMode.Fussmarsch, land.indexOf("Gareth"), land.indexOf("Punin")))
        val sea = Distances.getPoints(Times.TravelMode.Schiff)
        // Havena – Thorwal: 3,5 Tage auf See à 150 Meilen
        assertEquals(525, distances.getMiles(Times.TravelMode.Schiff, sea.indexOf("Havena"), sea.indexOf("Thorwal")))
        assertEquals(0, distances.getMiles(Times.TravelMode.Schiff, sea.indexOf("Riva"), sea.indexOf("Riva")))
    }

    @Test
    fun pointListsAreSortedForLookup() {
        for (mode in listOf(Times.TravelMode.Fussmarsch, Times.TravelMode.Schiff)) {
            val points = Distances.getPoints(mode).toList()
            assertEquals(points.sorted(), points)
        }
    }

    @Test
    fun durationIsRoundedToHalfDays() {
        assertEquals("ca. 0 Tage", TimesFragment.formatDuration(0.0))
        assertEquals("ca. 2 Tage", TimesFragment.formatDuration(2.24))
        assertEquals("ca. 2 1/2 Tage", TimesFragment.formatDuration(2.25))
        assertEquals("ca. 2 1/2 Tage", TimesFragment.formatDuration(2.74))
        assertEquals("ca. 3 Tage", TimesFragment.formatDuration(2.75))
    }

    @Test
    fun randomEventTablesAreComplete() {
        assertEquals(4, RandomEvents.EVENTS.size) // alle Kategorien außer Taverne
        RandomEvents.EVENTS.forEach { table ->
            assertEquals(20, table.size)
            table.forEach { assertEquals(6, it.size) }
        }
        assertEquals(20, RandomEvents.OVERNIGHT_IN_THE_WILD.size)
        assertEquals(20, RandomEvents.TAVERN_EVENTS.size)
        assertEquals(listOf("Stadt", "Landstraße", "Dorf", "Wildnis", "Taverne"), RandomEvents.getCategoryDescs().toList())
    }

    @Test
    fun randomEventUsesDice() {
        Dice.source = { it - 1 } // immer der höchste Wurf
        assertEquals(RandomEvents.TAVERN_EVENTS[19], RandomEvents.getRandomEvent(RandomEvents.EventCategories.Taverne))
        assertEquals(RandomEvents.EVENTS[0][19][5], RandomEvents.getRandomEvent(RandomEvents.EventCategories.Stadt))
        val wild = RandomEvents.getRandomEvent(RandomEvents.EventCategories.Wildnis)
        assertTrue(wild.startsWith(RandomEvents.EVENTS[3][19][5]))
        assertTrue(wild.endsWith("Übernachtungsplatz: " + RandomEvents.OVERNIGHT_IN_THE_WILD[19]))
    }
}
