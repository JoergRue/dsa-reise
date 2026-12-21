package de.joerg_ruedenauer.dsa.reise.avesmaps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Prüft den avesmaps-Client mit echten Antworten (Test-Ressourcen) und einem Schein-Transport, ohne Netz. */
class AvesmapsClientTest {

    private val allWays = Wegart.entries.toSet()

    /** Schein-Transport: liefert der Reihe nach die Antworten und merkt sich URLs und Pausen. */
    private class Fake(vararg answers: () -> HttpAnswer) {
        val queue = ArrayDeque(answers.toList())
        val urls = ArrayList<String>()
        val agents = ArrayList<String>()
        var sleptMillis = 0L
        val waits = ArrayList<Int>()

        fun client(now: Long = 0L) = AvesmapsClient(
            userAgent = "Test/1.0",
            transport = { url, agent ->
                urls.add(url)
                agents.add(agent)
                queue.removeFirst()()
            },
            sleep = { sleptMillis += it },
            now = { now },
        )
    }

    private fun resource(name: String): String =
        Thread.currentThread().contextClassLoader!!.getResourceAsStream("avesmaps/$name")!!
            .bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun ok(name: String) = { HttpAnswer(200, resource(name)) }

    private fun expectError(expected: String, block: () -> Unit) {
        try {
            block()
            fail("AvesmapsException erwartet")
        } catch (e: AvesmapsException) {
            assertEquals(expected, e.message)
        }
    }

    @Test
    fun buildsUrlWithEncodedNamesAndWays() {
        assertEquals(
            "https://avesmaps.de/api/v1/route?von=Al%27Anfa&nach=Neu%20Punin&wege=land%2Cfluss%2Csee",
            AvesmapsClient.buildUrl(" Al'Anfa ", "Neu Punin", allWays),
        )
        assertEquals(
            "https://avesmaps.de/api/v1/route?von=Gareth&nach=Punin&wege=land%2Csee",
            AvesmapsClient.buildUrl("Gareth", "Punin", setOf(Wegart.See, Wegart.Land)),
        )
    }

    @Test
    fun sendsUserAgent() {
        val fake = Fake(ok("route_gareth_punin.json"))
        fake.client().getRoute("Gareth", "Punin", allWays)
        assertEquals(listOf("Test/1.0"), fake.agents)
        assertEquals("DSA-Reise/1.2 (Android; +https://github.com/JoergRue/dsa-reise)", AvesmapsClient.userAgent("1.2"))
        assertEquals(AvesmapsClient.DEFAULT_USER_AGENT, AvesmapsClient.userAgent(null))
    }

    @Test
    fun noWaysAllowedFailsWithoutRequest() {
        val fake = Fake()
        expectError(Messages.NO_WAYS_ALLOWED) { fake.client().getRoute("Gareth", "Punin", emptySet()) }
        assertTrue(fake.urls.isEmpty())
    }

    @Test
    fun parsesRoute() {
        val route = Fake(ok("route_gareth_punin.json")).client().getRoute("gareth", "punin", allWays) as Route
        assertEquals("Gareth", route.start)
        assertEquals("Punin", route.end)
        assertEquals(324.05, route.miles, 1e-9)
        assertEquals(19, route.sections.size)
        val river = route.sections.single { it.art == "Flussweg" }
        assertEquals("riverSailer", river.mittel)
        assertEquals(listOf("Yaquir"), river.wege)
        assertEquals(route.miles, route.sections.sumOf { it.miles }, 0.1)
        assertTrue(route.hinweise.isEmpty())
    }

    @Test
    fun noConnectionBetweenPlacesIsAnAnswer() {
        val answer = Fake(ok("route_kein_zusammenhang.json")).client().getRoute("Gareth", "Thorwal", setOf(Wegart.Fluss))
        assertEquals("kein_zusammenhang", (answer as NoRoute).grund)
        assertEquals(Messages.NO_CONNECTION_BETWEEN, Messages.noRoute(answer))
        assertEquals(Messages.ONLY_BLOCKED, Messages.noRoute(NoRoute("gesperrt")))
        assertEquals(Messages.NO_ROUTE, Messages.noRoute(NoRoute(null)))
    }

    @Test
    fun unknownPlaceNamesTheField() {
        val notFound = { HttpAnswer(404, resource("fehler_ort_unbekannt.json")) }
        expectError("Den Zielort „Nirgendwo“ kennt avesmaps.de nicht, oder der Name ist nicht eindeutig.") {
            Fake(notFound).client().getRoute("Gareth", " Nirgendwo ", allWays)
        }
        val startUnknown = { HttpAnswer(404, """{"error":{"code":"place_not_found","message":"x","details":{"feld":"von"}}}""") }
        expectError(Messages.unknownStart("Irgendwo")) { Fake(startUnknown).client().getRoute("Irgendwo", "Punin", allWays) }
    }

    @Test
    fun otherErrorsHaveGermanMessages() {
        val cases = mapOf(
            HttpAnswer(400, """{"error":{"code":"validation_failed","message":"x"}}""") to Messages.INVALID_REQUEST,
            HttpAnswer(410, """{"error":{"code":"api_gone","message":"x"}}""") to Messages.API_GONE,
            HttpAnswer(422, """{"error":{"code":"route_too_large","message":"x"}}""") to Messages.TOO_LARGE,
            HttpAnswer(500, "Internal Server Error") to Messages.serverError(500),
            HttpAnswer(302, "") to Messages.unexpectedStatus(302),
            HttpAnswer(200, "<html>Wartung</html>") to Messages.UNEXPECTED_ANSWER,
            HttpAnswer(200, """{"vertrag":2,"gefunden":false}""") to Messages.UNKNOWN_CONTRACT,
        )
        for ((answer, message) in cases) expectError(message) { Fake({ answer }).client().getRoute("A", "B", allWays) }
    }

    @Test
    fun networkProblems() {
        expectError(Messages.NO_CONNECTION) { Fake({ throw IOException("offline") }).client().getRoute("A", "B", allWays) }
        expectError(Messages.TIMEOUT) { Fake({ throw SocketTimeoutException() }).client().getRoute("A", "B", allWays) }
    }

    @Test
    fun waitsForRetryAfterAndRetries() {
        val fake = Fake(
            { HttpAnswer(429, """{"error":{"code":"rate_limited","message":"x"}}""", "3") },
            { HttpAnswer(503, """{"error":{"code":"server_busy","message":"x"}}""", "2") },
            ok("route_havena_thorwal.json"),
        )
        val route = fake.client().getRoute("Havena", "Thorwal", allWays, onWait = { fake.waits.add(it) }) as Route
        assertEquals("Thorwal", route.end)
        assertEquals(listOf(3, 2), fake.waits)
        assertEquals(5_000L, fake.sleptMillis)
        assertEquals(3, fake.urls.size)
        assertEquals(1, fake.urls.distinct().size)
    }

    @Test
    fun reportsWaitTimes() {
        val waits = ArrayList<Int>()
        val fake = Fake({ HttpAnswer(429, "", "4") }, ok("route_nur_land.json"))
        fake.client().getRoute("Punin", "Gareth", setOf(Wegart.Land), onWait = { waits.add(it) })
        assertEquals(listOf(4), waits)
        assertEquals("avesmaps.de ist ausgelastet, neuer Versuch in 4 s ...", Messages.waiting(4))
    }

    @Test
    fun missingRetryAfterOn429WaitsDefault() {
        val fake = Fake({ HttpAnswer(429, "<html>429</html>") }, ok("route_nur_land.json"))
        fake.client().getRoute("Punin", "Gareth", setOf(Wegart.Land))
        assertEquals(AvesmapsClient.DEFAULT_WAIT_SECONDS * 1000L, fake.sleptMillis)
    }

    @Test
    fun retryAfterAsHttpDate() {
        val now = 1_800_000_000_000L
        val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US).apply { timeZone = TimeZone.getTimeZone("GMT") }
        val date = format.format(Date(now + 7_000))
        val fake = Fake({ HttpAnswer(503, "", date) }, ok("route_nur_land.json"))
        fake.client(now).getRoute("Punin", "Gareth", setOf(Wegart.Land))
        assertEquals(7_000L, fake.sleptMillis)
    }

    @Test
    fun givesUpAfterMaxRetries() {
        val busy = { HttpAnswer(429, "", "1") }
        val fake = Fake(busy, busy, busy)
        expectError(Messages.busy(429, 1)) { fake.client().getRoute("A", "B", allWays) }
        assertEquals(AvesmapsClient.MAX_RETRIES + 1, fake.urls.size)
    }

    @Test
    fun longWaitIsReportedInsteadOfBlocking() {
        val fake = Fake({ HttpAnswer(503, "", "120") })
        expectError("avesmaps.de ist gerade ausgelastet. Bitte in etwa 120 Sekunden erneut versuchen.") {
            fake.client().getRoute("A", "B", allWays)
        }
        assertEquals(0L, fake.sleptMillis)
        assertEquals("Zu viele Anfragen an avesmaps.de. Bitte in etwa 40 Sekunden erneut versuchen.", Messages.busy(429, 40))
    }

    @Test
    fun unavailableWithoutRetryAfter() {
        val tooComplex = { HttpAnswer(503, """{"error":{"code":"routing_unavailable","message":"x","details":{"grund":"zu_aufwendig"}}}""") }
        expectError(Messages.TOO_COMPLEX) { Fake(tooComplex).client().getRoute("A", "B", allWays) }
        val down = { HttpAnswer(503, """{"error":{"code":"database_unavailable","message":"x"}}""") }
        expectError(Messages.UNAVAILABLE) { Fake(down).client().getRoute("A", "B", allWays) }
    }

    @Test
    fun cancelDuringWait() {
        val fake = Fake({ HttpAnswer(429, "", "10") }, ok("route_nur_land.json"))
        var checks = 0
        try {
            fake.client().getRoute("A", "B", allWays, isCancelled = { ++checks > 2 })
            fail("Abbruch erwartet")
        } catch (_: AvesmapsCancelledException) {
        }
        assertEquals(2_000L, fake.sleptMillis)
        assertEquals(1, fake.urls.size)
    }

    @Test
    fun hintsAreTranslatedAndUnknownOnesSkipped() {
        val route = Route("A", "B", 1.0, emptyList(), listOf("querfeldein", "neu_unbekannt", "keine_freie_see"))
        assertEquals(
            listOf("Ein Teil der Route führt querfeldein.", "Für die Seereise gibt es hier keine Schiffsverbindung."),
            Messages.hints(route),
        )
        assertFalse(Messages.hints(route).any { it.contains("neu_unbekannt") })
    }
}
