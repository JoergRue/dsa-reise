package de.joerg_ruedenauer.dsa.reise.avesmaps

import de.joerg_ruedenauer.dsa.reise.traveltimes.Stage
import de.joerg_ruedenauer.dsa.reise.traveltimes.Times.TravelMode
import org.junit.Assert.assertEquals
import org.junit.Test

/** Prüft, wie echte avesmaps-Routen (Test-Ressourcen) zu Etappen zusammengefasst werden. */
class RouteStagesTest {

    private fun route(name: String): Route {
        val text = Thread.currentThread().contextClassLoader!!.getResourceAsStream("avesmaps/$name")!!
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseRoute(text) as Route
    }

    private fun stages(name: String, prefs: RoutePreferences = RoutePreferences(riverVehicle = 2, seaVehicle = 3)): List<Stage> {
        var id = 10
        return routeToStages(route(name), prefs) { id++ }
    }

    private fun describe(stage: Stage) =
        "${stage.id} ${stage.start} -> ${stage.end} ${stage.miles} ${stage.travelMode} ${stage.terrain} ${stage.wayOrShip} ${stage.weatherOrTool}"

    @Test
    fun landThenRiver() {
        assertEquals(
            listOf(
                "10 Gareth -> Anleger (Yaquir) 208 Fussmarsch 0 0 0", // überwiegend Reichsstraße, mit Umsteigen
                "11 Anleger (Yaquir) -> Punin 116 Schiff 0 2 0", // Flusssegler laut Einstellung
            ),
            stages("route_gareth_punin.json").map(::describe),
        )
    }

    @Test
    fun seaOnlyWithTransfers() {
        assertEquals(
            listOf("10 Havena -> Thorwal 419 Schiff 1 3 0"),
            stages("route_havena_thorwal.json").map(::describe),
        )
    }

    @Test
    fun shortPiecesAreMergedIntoNeighbours() {
        // Fluss 2 Meilen, Straße 1 Meile, Fluss 333 Meilen, See: die kurzen Stücke werden keine eigene Etappe
        val result = stages("route_gareth_alanfa.json")
        assertEquals(
            listOf(
                "10 Gareth -> Hafen 342 Schiff 0 2 0",
                "11 Hafen -> Al'Anfa 1764 Schiff 1 3 0",
            ),
            result.map(::describe),
        )
        assertEquals(2106, result.sumOf { it.miles })
    }

    @Test
    fun landOnlyUsesLandModeFromSettings() {
        assertEquals(
            listOf("10 Punin -> Gareth 318 Wanderritt 0 0 0"),
            stages("route_nur_land.json", RoutePreferences(landMode = TravelMode.Wanderritt)).map(::describe),
        )
    }

    @Test
    fun mainLandWayIsTheLongest() {
        val sections = listOf(
            RouteSection("Weg", "groupFoot", listOf("Alter Weg"), 40.0),
            RouteSection("Pfad", "groupFoot", emptyList(), 10.0),
            RouteSection("Querfeldein", "groupFoot", emptyList(), 30.0),
            RouteSection("Neue Wegart", "groupFoot", emptyList(), 5.0),
        )
        val result = routeToStages(Route("A", "B", 85.0, sections, emptyList()), RoutePreferences()) { 1 }
        assertEquals(listOf("1 A -> B 85 Fussmarsch 0 2 0"), result.map(::describe))
    }

    @Test
    fun unknownKindsFollowTheTravelMeans() {
        val sections = listOf(
            RouteSection("Strasse", "groupFoot", emptyList(), 20.0),
            RouteSection("Kanal", "riverRowboat", listOf("Kanal"), 20.0),
            RouteSection("Hochsee", "seaGalley", emptyList(), 20.0),
        )
        val result = routeToStages(Route("A", "B", 60.0, sections, emptyList()), RoutePreferences(riverVehicle = 6, seaVehicle = 5)) { 1 }
        assertEquals(
            listOf(
                "1 A -> Anleger (Kanal) 20 Fussmarsch 0 1 0",
                "1 Anleger (Kanal) -> Hafen 20 Schiff 0 6 0",
                "1 Hafen -> B 20 Schiff 1 5 0",
            ),
            result.map(::describe),
        )
    }

    @Test
    fun routeWithoutSectionsBecomesOneStage() {
        val result = routeToStages(Route("A", "A", 0.0, emptyList(), emptyList()), RoutePreferences()) { 7 }
        assertEquals(listOf("7 A -> A 1 Fussmarsch 0 0 0"), result.map(::describe))
    }
}
