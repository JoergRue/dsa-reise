package de.joerg_ruedenauer.dsa.reise.weather

import android.content.SharedPreferences

/** Wetter eines Tages; die konkreten Klassen gehören zu den Regelwerken „Wege des Meisters" und „Wege des Entdeckers". */
abstract class Weather {

    abstract val description: String
    abstract val imgId: Int
    abstract val maxTemp: Double
    abstract val minTemp: Double
    abstract val windDesc: String
    abstract val additionalLabel: String
    abstract val additionalDesc: String

    abstract fun save(editor: SharedPreferences.Editor, prefix: String)

    companion object {
        /** Präfix des Preference-Schlüssels, der das Regelwerk des gespeicherten Wetters angibt (0 = WdM, 1 = WdE). */
        internal const val RULES = "WEATHER_RULES"

        fun load(prefs: SharedPreferences, prefix: String): Weather =
            if (prefs.getInt(RULES + prefix, 0) == 1) {
                WegeDesEntdeckersWeather.load(prefs, prefix)
            } else {
                WegeDesMeistersWeather.load(prefs, prefix)
            }
    }
}
