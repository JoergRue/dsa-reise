package de.joerg_ruedenauer.dsa.reise.avespfade

/** Zwischenspeicher der von avespfade.de geladenen Orte. */
object KnownPoints {

    private var labels: List<String>? = null
    private var ids: Map<String, Int> = emptyMap()

    /** Ortsnamen in der Reihenfolge des Dienstes; null, solange nichts geladen wurde. */
    val knownPoints: Array<String>? get() = labels?.toTypedArray()

    fun setKnownPoints(points: List<KnownPoint>) {
        labels = points.map { it.label }
        ids = points.associate { it.label to it.value }
    }

    /** ID des Orts oder -1, wenn er unbekannt ist. */
    fun getPointId(pointName: String): Int = ids[pointName] ?: -1
}
