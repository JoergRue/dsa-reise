package de.joerg_ruedenauer.dsa.reise.avesmaps

import de.joerg_ruedenauer.dsa.reise.traveltimes.Stage
import de.joerg_ruedenauer.dsa.reise.traveltimes.Times
import kotlin.math.roundToInt

/** Vorgaben aus den Einstellungen, mit denen eine Route in Etappen umgesetzt wird. */
class RoutePreferences(
    /** Fußmarsch oder Wanderritt für Landwege. */
    val landMode: Times.TravelMode = Times.TravelMode.Fussmarsch,
    /** Index des Flussfahrzeugs in [Times.ways] (Schiff, Fluss). */
    val riverVehicle: Int = 0,
    /** Index des Seefahrzeugs in [Times.ways] (Schiff, Meer). */
    val seaVehicle: Int = 0,
)

/**
 * Fasst die vielen kleinen Abschnitte einer avesmaps-Route zu Etappen zusammen: je
 * zusammenhängendem Stück an Land, auf dem Fluss oder auf See eine Etappe. An Land bestimmt die
 * Wegart mit den meisten Meilen den Weg der Etappe. Abschnitte zum Umsteigen zählen zur
 * vorigen Etappe (am Anfang zur ersten).
 *
 * avesmaps.de nennt nur Start und Ziel; Umsteigeorte heißen deshalb „Anleger (Fluss)“ bzw. „Hafen“.
 */
fun routeToStages(route: Route, prefs: RoutePreferences, nextId: () -> Int): List<Stage> {
    val groups = ArrayList<Group>()
    var pendingTransferMiles = 0.0
    for (section in route.sections) {
        val kind = kindOf(section)
        if (kind == null) {
            if (groups.isEmpty()) pendingTransferMiles += section.miles else groups.last().miles += section.miles
            continue
        }
        if (groups.isEmpty() || groups.last().kind != kind) groups.add(Group(kind))
        groups.last().add(section)
    }
    if (groups.isEmpty()) groups.add(Group(Kind.Land))
    groups.first().miles += pendingTransferMiles
    mergeShortGroups(groups)

    return groups.mapIndexed { i, group ->
        val start = if (i == 0) route.start else transferName(groups[i - 1], group)
        val end = if (i == groups.lastIndex) route.end else transferName(group, groups[i + 1])
        val (mode, terrain, way) = when (group.kind) {
            Kind.Land -> Triple(prefs.landMode, 0, group.mainLandWay())
            Kind.Fluss -> Triple(Times.TravelMode.Schiff, 0, prefs.riverVehicle)
            Kind.See -> Triple(Times.TravelMode.Schiff, 1, prefs.seaVehicle)
        }
        Stage(nextId(), mode, terrain, way, 0, start, end, group.miles.roundToInt().coerceAtLeast(1))
    }
}

private enum class Kind { Land, Fluss, See }

private class Group(val kind: Kind) {
    var miles = 0.0
    val landWayMiles = DoubleArray(LAND_WAYS)
    var firstWayName: String? = null
    var lastWayName: String? = null

    fun add(section: RouteSection) {
        miles += section.miles
        if (kind == Kind.Land) landWayMiles[landWay(section.art)] += section.miles
        section.wege.firstOrNull()?.let { if (firstWayName == null) firstWayName = it }
        section.wege.lastOrNull()?.let { lastWayName = it }
    }

    /** Übernimmt [other] (davor, wenn [before], sonst dahinter) in diese Gruppe. */
    fun absorb(other: Group, before: Boolean) {
        miles += other.miles
        for (i in landWayMiles.indices) landWayMiles[i] += other.landWayMiles[i]
        if (other.kind != kind) return
        if (before) firstWayName = other.firstWayName ?: firstWayName
        else lastWayName = other.lastWayName ?: lastWayName
    }

    /** Index der Wegart mit den meisten Meilen (bei Gleichstand die bessere). */
    fun mainLandWay(): Int = landWayMiles.indices.maxByOrNull { landWayMiles[it] * 1000 - it } ?: 1
}

/** Kürzere Stücke (etwa ein kurzer Fußweg zwischen zwei Anlegern) werden keine eigene Etappe. */
private const val MIN_STAGE_MILES = 3.0

/**
 * Schlägt das jeweils kürzeste Stück unter [MIN_STAGE_MILES] dem längeren Nachbarn zu und fasst
 * danach gleichartige Nachbarn zusammen, bis keine kurzen Stücke mehr übrig sind.
 */
private fun mergeShortGroups(groups: MutableList<Group>) {
    while (groups.size > 1) {
        val index = groups.indices.filter { groups[it].miles < MIN_STAGE_MILES }.minByOrNull { groups[it].miles } ?: break
        val short = groups.removeAt(index)
        val previous = groups.getOrNull(index - 1)
        val next = groups.getOrNull(index)
        if (next == null || (previous != null && previous.miles >= next.miles)) previous!!.absorb(short, before = false)
        else next.absorb(short, before = true)
        var i = 0
        while (i < groups.size - 1) {
            if (groups[i].kind == groups[i + 1].kind) groups[i].absorb(groups.removeAt(i + 1), before = false) else i++
        }
    }
}

/** Landwege in der Reihenfolge von [Times.ways] (Fußmarsch/Wanderritt, eben): gepflastert, normal, Weg, Pfad, querfeldein. */
private const val LAND_WAYS = 5

private fun landWay(art: String): Int = when (art.lowercase()) {
    "reichsstrasse" -> 0
    "strasse" -> 1
    "weg" -> 2
    "pfad" -> 3
    "querfeldein" -> 4
    else -> 1
}

/** null für Umsteigen, sonst die Art des Abschnitts; unbekannte Werte nach dem Reisemittel. */
private fun kindOf(section: RouteSection): Kind? {
    val art = section.art.lowercase()
    val mittel = section.mittel.lowercase()
    return when {
        art == "umsteigen" -> null
        art == "flussweg" || mittel.startsWith("river") -> Kind.Fluss
        art == "seeweg" || mittel.contains("ship") || mittel.startsWith("sea") -> Kind.See
        else -> Kind.Land
    }
}

private fun transferName(before: Group, after: Group): String = when {
    before.kind == Kind.See || after.kind == Kind.See -> "Hafen"
    after.kind == Kind.Fluss -> after.firstWayName?.let { "Anleger ($it)" } ?: "Anleger"
    before.kind == Kind.Fluss -> before.lastWayName?.let { "Anleger ($it)" } ?: "Anleger"
    else -> "Unbekannt"
}
