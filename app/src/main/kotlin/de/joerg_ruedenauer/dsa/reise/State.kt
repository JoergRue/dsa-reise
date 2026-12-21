package de.joerg_ruedenauer.dsa.reise

import de.joerg_ruedenauer.dsa.reise.dates.Date
import de.joerg_ruedenauer.dsa.reise.dates.DateCalc
import de.joerg_ruedenauer.dsa.reise.events.RandomEvents
import de.joerg_ruedenauer.dsa.reise.weather.Climate
import de.joerg_ruedenauer.dsa.reise.weather.Weather

/** Gemeinsamer Zustand der Activities: aktuelles Datum samt Verlauf, Wetter und Auswahlen. */
object State {

    var date = Date(1, 1, 1034)
        private set

    /** Frühere Daten für die Zurück-Taste. */
    private val history = ArrayList<Date>()

    var inputCalc = DateCalc.InputCalculations.BF
    var climateRule = Climate.Rules.WegeDesMeisters
    lateinit var weather: Weather
    var lastWeather: Weather? = null

    /** Klimazone (Index in [Climate.getZoneTitles]). */
    var climate = 0
    var randomEventCategory = RandomEvents.EventCategories.Stadt

    fun setDate(date: Date, addOldDateToHistory: Boolean) {
        rememberDate(addOldDateToHistory)
        this.date = date
    }

    fun incDate(addOldDateToHistory: Boolean) {
        rememberDate(addOldDateToHistory)
        date.inc()
    }

    fun decDate(addOldDateToHistory: Boolean) {
        rememberDate(addOldDateToHistory)
        date.dec()
    }

    /** Kehrt zum letzten Datum im Verlauf zurück; false, wenn der Verlauf leer ist. */
    fun historyBack(): Boolean {
        if (history.isEmpty()) return false
        date = history.removeAt(history.size - 1)
        return true
    }

    private fun rememberDate(remember: Boolean) {
        if (remember) history.add(date.copy())
    }
}
