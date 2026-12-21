package de.joerg_ruedenauer.dsa.reise.weather

import android.content.SharedPreferences

/** Wetter nach „Wege des Entdeckers": Bewölkung, Wind und Niederschlag als Stufen. */
internal class WegeDesEntdeckersWeather(
    val clouds: Int,
    val wind: Int,
    val precipitation: Int,
    imgId: Int,
    override val minTemp: Double,
    override val maxTemp: Double,
) : Weather() {

    override var imgId: Int = imgId
        private set

    override val description: String get() = CLOUD_DESCS[clouds]
    override val windDesc: String get() = WIND_DESCS[wind]
    override val additionalLabel: String get() = "Niederschlag:"
    override val additionalDesc: String get() = PRECIPITATION_DESCS[precipitation]

    override fun save(editor: SharedPreferences.Editor, prefix: String) {
        editor.putInt(RULES + prefix, 1)
        editor.putInt(CLOUD + prefix, clouds)
        editor.putInt(WIND + prefix, wind)
        editor.putInt(PREC + prefix, precipitation)
        editor.putInt(IMG + prefix, imgId)
        editor.putFloat(MINTEMP + prefix, minTemp.toFloat())
        editor.putFloat(MAXTEMP + prefix, maxTemp.toFloat())
    }

    companion object {
        private val CLOUD_DESCS = arrayOf(
            "völlig wolkenlos", "einzelne Wolken", "bewölkt mit Wolkenlücken", "geschlossene Wolkendecke",
        )
        private val WIND_DESCS = arrayOf(
            "windstill", "leichter Wind", "sanfte Brise", "frische Brise", "steife Brise", "starker Wind", "Sturm",
        )
        private val PRECIPITATION_DESCS = arrayOf(
            "keiner", "Nieselregen", "ergiebiger Regen", "Wolkenbruch",
            "ein paar Flocken", "ergiebiger Schneefall", "Dauerschnee",
        )

        private const val CLOUD = "WEATHER_CLOUD"
        private const val WIND = "WEATHER_WIND"
        private const val PREC = "WEATHER_PREC"
        private const val IMG = "WEATHER_IMG"
        private const val MINTEMP = "WEATHER_MINTEMP"
        private const val MAXTEMP = "WEATHER_MAXTEMP"

        fun load(prefs: SharedPreferences, prefix: String): WegeDesEntdeckersWeather {
            val img = prefs.getInt(IMG + prefix, 0)
            val weather = WegeDesEntdeckersWeather(
                clouds = prefs.getInt(CLOUD + prefix, 0),
                wind = prefs.getInt(WIND + prefix, 0),
                precipitation = prefs.getInt(PREC + prefix, 0),
                imgId = img,
                minTemp = prefs.getFloat(MINTEMP + prefix, 10.0f).toDouble(),
                maxTemp = prefs.getFloat(MAXTEMP + prefix, 20.0f).toDouble(),
            )
            // Ressourcen-IDs können sich zwischen App-Versionen ändern; daher neu bestimmen.
            weather.imgId = Climate.getImageId(weather, img)
            return weather
        }
    }
}
