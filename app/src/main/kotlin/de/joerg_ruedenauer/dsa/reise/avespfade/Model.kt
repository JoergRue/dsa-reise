package de.joerg_ruedenauer.dsa.reise.avespfade

/** Ein Ort, den avespfade.de kennt. */
class KnownPoint(val value: Int, val label: String)

/** Erlaubte Verkehrswege und Geschwindigkeiten (Meilen je Stunde) für die Routensuche. */
class Options(
    val landSpeed: Double,
    val riverSpeed: Double,
    val seaSpeed: Double,
    val useLand: Boolean,
    val useRiver: Boolean,
    val useSea: Boolean,
)

/** Ein Abschnitt der Route ("Gesamtweg" in der Antwort von avespfade.de). */
internal class RouteSegment(
    /** Name des Orts am Ende des Abschnitts (beim ersten Eintrag: der Startort). */
    val name: String?,
    /** Art des Verkehrswegs, 1-basiert, siehe [WayType]. */
    val streckentyp: Int,
    /** Länge in Meilen. */
    val dist: Double,
)

/** Streckentypen von avespfade.de in der Reihenfolge ihrer Nummern (ab 1). */
internal enum class WayType {
    Reichsstrasse,
    Strasse,
    Weg,
    Wald,
    Gebirge,
    Wueste,
    Stromauf,
    Stromab,
    Meer,
    Gelaende,
    Gebirgspass,
    See,
}
