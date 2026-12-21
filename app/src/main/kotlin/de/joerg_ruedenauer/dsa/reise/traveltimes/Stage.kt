package de.joerg_ruedenauer.dsa.reise.traveltimes

import java.io.Serializable

/**
 * Eine Reiseetappe. [terrain], [wayOrShip] und [weatherOrTool] sind Indizes in die
 * Auswahllisten, deren Bedeutung von [travelMode] abhängt.
 */
class Stage(
    val id: Int,
    var travelMode: Times.TravelMode = Times.TravelMode.Fussmarsch,
    var terrain: Int = 0,
    var wayOrShip: Int = 0,
    var weatherOrTool: Int = 0,
    var start: String = "",
    var end: String = "",
    var miles: Int = 0,
) : Serializable {

    override fun toString(): String = "${start.ifEmpty { "Unbekannt" }} -> ${end.ifEmpty { "Unbekannt" }}"

    companion object {
        private const val serialVersionUID = 1L
    }
}
