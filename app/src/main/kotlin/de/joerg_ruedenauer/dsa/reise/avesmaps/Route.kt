package de.joerg_ruedenauer.dsa.reise.avesmaps

import org.json.JSONException
import org.json.JSONObject

/** Wegarten, die bei der Routensuche erlaubt sein können (Parameter `wege`). */
enum class Wegart(val apiName: String) {
    Land("land"),
    Fluss("fluss"),
    See("see"),
}

/** Ein Abschnitt einer Reise (Eintrag in `etappen`). */
class RouteSection(
    /** Wegart, etwa `Reichsstrasse`, `Weg`, `Flussweg`, `Seeweg` oder `Umsteigen`. */
    val art: String,
    /** Reisemittel, etwa `groupFoot`, `riverSailer` oder `cargoShip`. */
    val mittel: String,
    /** Namen der benutzten Wege (Straßen, Flüsse); oft leer. */
    val wege: List<String>,
    val miles: Double,
)

/** Antwort auf eine Routenanfrage: entweder eine Reise oder die Auskunft, dass es keine gibt. */
sealed interface RouteAnswer

/** Eine gefundene Reise; [start] und [end] sind die Namen, wie avesmaps.de sie führt. */
class Route(
    val start: String,
    val end: String,
    val miles: Double,
    val sections: List<RouteSection>,
    /** Kennwörter wie `querfeldein`; unbekannte werden mitgeliefert und beim Anzeigen übersprungen. */
    val hinweise: List<String>,
) : RouteAnswer

/** Keine Route; [grund] ist `kein_zusammenhang`, `gesperrt` oder null. */
class NoRoute(val grund: String?) : RouteAnswer

/** Liest die Antwort von `GET /api/v1/route` (Status 200). */
internal fun parseRoute(text: String): RouteAnswer {
    try {
        val json = JSONObject(text)
        if (json.optInt("vertrag", -1) != CONTRACT_VERSION) throw AvesmapsException(Messages.UNKNOWN_CONTRACT)
        if (!json.getBoolean("gefunden")) {
            return NoRoute(json.optString("grund").ifEmpty { null })
        }
        val places = json.getJSONArray("orte")
        val sectionsJson = json.getJSONArray("etappen")
        val sections = (0 until sectionsJson.length()).map { i ->
            val section = sectionsJson.getJSONObject(i)
            val ways = section.optJSONArray("wege")
            RouteSection(
                art = section.getString("art"),
                mittel = section.getString("mittel"),
                wege = if (ways == null) emptyList() else (0 until ways.length()).map { ways.getString(it) },
                miles = section.getDouble("meilen"),
            )
        }
        val hints = json.optJSONArray("hinweise")
        return Route(
            start = places.getJSONObject(0).getString("name"),
            end = places.getJSONObject(places.length() - 1).getString("name"),
            miles = json.getDouble("meilen"),
            sections = sections,
            hinweise = if (hints == null) emptyList() else (0 until hints.length()).map { hints.getString(it) },
        )
    } catch (_: JSONException) {
        throw AvesmapsException(Messages.UNEXPECTED_ANSWER)
    }
}

/** Fassung der Schnittstelle, für die dieser Client geschrieben ist (Feld `vertrag`). */
internal const val CONTRACT_VERSION = 1
