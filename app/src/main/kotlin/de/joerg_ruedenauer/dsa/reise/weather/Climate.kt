package de.joerg_ruedenauer.dsa.reise.weather

/**
 * Klimazonen und Wetterwürfe eines Regelwerks. Über die statischen Methoden im Companion
 * wird immer das aktuell gewählte Regelwerk ([setRules]) verwendet.
 */
abstract class Climate {

    enum class Rules {
        WegeDesMeisters,
        WegeDesEntdeckers,
    }

    protected abstract val titles: Array<String>
    protected abstract val defaultZoneIndex: Int
    protected abstract fun doRollWeather(zone: Int, month: Int): Weather

    /** Liefert neues Wetter für den Folgetag; bleibt das Wetter gleich, wird [oldWeather] selbst zurückgegeben. */
    protected abstract fun doChangeWeather(oldWeather: Weather, zone: Int, month: Int): Weather
    protected abstract fun doGetImageId(weather: Weather, defaultId: Int): Int

    companion object {
        private var currentRules: Climate? = null

        private val rules: Climate
            get() = currentRules ?: WegeDesMeistersClimate().also { currentRules = it }

        fun setRules(rules: Rules) {
            currentRules = when (rules) {
                Rules.WegeDesMeisters -> WegeDesMeistersClimate()
                Rules.WegeDesEntdeckers -> WegeDesEntdeckersClimate()
            }
        }

        fun getZoneTitles(): Array<String> = rules.titles

        fun getZoneTitle(zone: Int): String = getZoneTitles()[zone]

        fun getDefaultZone(): Int = rules.defaultZoneIndex

        fun rollWeather(zone: Int, month: Int): Weather = rules.doRollWeather(zone, month)

        fun changeWeather(oldWeather: Weather, zone: Int, month: Int): Weather =
            rules.doChangeWeather(oldWeather, zone, month)

        /** Bild zum Wetter nach den aktuellen Regeln; ohne gewählte Regeln [defaultId]. */
        fun getImageId(weather: Weather, defaultId: Int): Int =
            currentRules?.doGetImageId(weather, defaultId) ?: defaultId
    }
}
