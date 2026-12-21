package de.joerg_ruedenauer.dsa.reise.avespfade

import android.content.Context
import de.joerg_ruedenauer.dsa.reise.traveltimes.Stage
import de.joerg_ruedenauer.dsa.reise.traveltimes.Stages
import de.joerg_ruedenauer.dsa.reise.traveltimes.Times
import de.joerg_ruedenauer.dsa.util.defaultPreferences
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

/**
 * Client für den Wegberechnungsdienst avespfade.de.
 *
 * Hinweis: avespfade.de wurde eingestellt (Nachfolger: avesmaps.de); die Aufrufe liefern
 * derzeit nur Fehler. Alle Methoden blockieren und dürfen nicht im Haupt-Thread laufen.
 */
object Service {

    private const val BASE_URL = "https://www.avespfade.de/ajax"
    private const val TIMEOUT_MS = 15_000

    /** Letzte Fehlermeldung; wird beim Lesen mit [takeLastError] zurückgesetzt. */
    private var lastError: String? = ""

    fun takeLastError(): String? = lastError.also { lastError = null }

    /** Alle bekannten Orte oder null bei einem Fehler. */
    fun getKnownPoints(): List<KnownPoint>? = try {
        val points = parseArray(httpGet("$BASE_URL/autocomplete.php")).map { json ->
            KnownPoint(json.getInt("value"), json.getString("label"))
        }
        if (points.isEmpty()) lastError = "Keine Orte erhalten."
        points
    } catch (e: Exception) {
        lastError = e.localizedMessage ?: e.toString()
        null
    }

    /** Route als Etappen, eine leere Liste, wenn keine Route gefunden wurde, oder null bei einem Fehler. */
    fun getRoute(startPoint: Int, endPoint: Int, options: Options, context: Context): List<Stage>? = try {
        val query = listOf(
            "orte[]" to startPoint,
            "orte[]" to endPoint,
            "land" to options.landSpeed,
            "fluss" to options.riverSpeed,
            "meer" to options.seaSpeed,
            "opt_land" to options.useLand,
            "opt_fluss" to options.useRiver,
            "opt_meer" to options.useSea,
            "opt_alt" to false,
            "opt_wechsel" to false,
        ).joinToString("&") { (key, value) -> "${encode(key)}=${encode(value.toString())}" }
        val routes = parseArray(httpGet("$BASE_URL/weg.php?$query"))
        val segments = routes.firstOrNull()?.optJSONArray("Gesamtweg")?.let { array ->
            (0 until array.length()).map { i ->
                val json = array.getJSONObject(i)
                val name = if (json.isNull("name")) null else json.optString("name").ifEmpty { null }
                RouteSegment(name, json.getInt("streckentyp"), json.getDouble("dist"))
            }
        }
        when {
            routes.isEmpty() -> {
                lastError = "Keine Antwort erhalten."
                emptyList()
            }
            segments == null || segments.size < 2 -> {
                lastError = "Keine Route gefunden."
                emptyList()
            }
            else -> convertRouteToStages(segments, RoutePreferences.read(context))
        }
    } catch (e: Exception) {
        lastError = e.localizedMessage ?: e.toString()
        null
    }

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) error("HTTP $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /** Der Dienst liefert entweder ein Array oder ein einzelnes Objekt. */
    private fun parseArray(text: String): List<JSONObject> =
        when (val value = JSONTokener(text).nextValue()) {
            is JSONArray -> (0 until value.length()).map { value.getJSONObject(it) }
            is JSONObject -> listOf(value)
            else -> error("Unerwartete Antwort")
        }

    /** Routing-Einstellungen aus den Einstellungen (pref_routing.xml). */
    private class RoutePreferences(val landMode: Times.TravelMode, val riverVehicle: Int, val seaVehicle: Int) {
        companion object {
            fun read(context: Context): RoutePreferences {
                val prefs = context.defaultPreferences()
                val modes = Times.TravelMode.entries
                return RoutePreferences(
                    landMode = modes[prefs.getString("land_movement", "0")!!.toInt()],
                    riverVehicle = prefs.getString("river_movement", "0")!!.toInt(),
                    seaVehicle = prefs.getString("sea_movement", "0")!!.toInt(),
                )
            }
        }
    }

    private class Conditions(val travelMode: Times.TravelMode, val terrain: Int, val wayOrShip: Int)

    /** Fasst aufeinanderfolgende Abschnitte mit gleichen Bedingungen zu Etappen zusammen. */
    private fun convertRouteToStages(segments: List<RouteSegment>, prefs: RoutePreferences): List<Stage> {
        fun conditions(streckentyp: Int): Conditions {
            require(streckentyp in 1..WayType.entries.size) { "Unbekannter Streckentyp '$streckentyp'" }
            val wayType = WayType.entries[streckentyp - 1]
            return Conditions(travelMode(wayType, prefs), terrain(wayType, prefs), wayOrShip(wayType, prefs))
        }

        val stages = ArrayList<Stage>()
        fun addStage(conditions: Conditions, start: String, end: String, distance: Double) {
            val stage = Stage(
                Stages.nextId, conditions.travelMode, conditions.terrain, conditions.wayOrShip, 0,
                start, end, distance.roundToInt(),
            )
            stages.add(stage)
            Stages.nextId = stage.id + 1
        }

        var current = conditions(segments[1].streckentyp)
        var distance = segments[1].dist
        require(distance >= 0) { "Negative Streckenlänge ($distance) erhalten" }
        var start = segments[0].name ?: UNKNOWN
        for (i in 2 until segments.size) {
            val next = conditions(segments[i].streckentyp)
            if (next.travelMode != current.travelMode || next.terrain != current.terrain || next.wayOrShip != current.wayOrShip) {
                // Bedingungen ändern sich: neue Etappe
                val end = segments[i - 1].name ?: UNKNOWN
                addStage(current, start, end, distance)
                current = next
                distance = segments[i].dist
                start = end
            } else {
                distance += segments[i].dist
            }
        }
        addStage(current, start, segments.last().name ?: UNKNOWN, distance)
        return stages
    }

    private const val UNKNOWN = "Unbekannt"

    private fun travelMode(wayType: WayType, prefs: RoutePreferences): Times.TravelMode = when (wayType) {
        WayType.Stromauf, WayType.Stromab, WayType.See, WayType.Meer -> Times.TravelMode.Schiff
        else -> prefs.landMode
    }

    private fun terrain(wayType: WayType, prefs: RoutePreferences): Int = when (wayType) {
        WayType.Meer -> 1
        WayType.Wald -> 1 // lichter Wald
        WayType.Gebirge, WayType.Gebirgspass -> 3
        WayType.Wueste -> if (prefs.landMode == Times.TravelMode.Wanderritt) 8 else 9 // Sandwüste
        else -> 0 // Fluss / See bzw. eben, offen
    }

    private fun wayOrShip(wayType: WayType, prefs: RoutePreferences): Int = when (wayType) {
        WayType.Stromauf, WayType.See -> prefs.riverVehicle
        WayType.Stromab -> when (prefs.riverVehicle) { // passendes Fahrzeug stromab
            6 -> 6
            4 -> 5
            2 -> 3
            else -> 1
        }
        WayType.Meer -> prefs.seaVehicle
        WayType.Strasse -> 1
        WayType.Weg -> 2
        WayType.Gebirge -> 1
        WayType.Gelaende -> 4
        else -> 0 // Reichsstraße, Wald, Wüste, Gebirgspass
    }
}
