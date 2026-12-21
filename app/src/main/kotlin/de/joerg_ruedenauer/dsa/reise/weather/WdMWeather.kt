package de.joerg_ruedenauer.dsa.reise.weather

import android.content.SharedPreferences

/** Wetter nach „Wege des Meisters": Beschreibung, Wind- und Temperaturstufe sowie der zugrunde liegende Wurf. */
internal class WegeDesMeistersWeather private constructor(
    override val description: String,
    imgId: Int,
    val wind: Int,
    val temperature: Int,
    val diceRoll: Int,
    override val minTemp: Double,
    override val maxTemp: Double,
) : Weather() {

    override var imgId: Int = imgId
        private set

    override val windDesc: String get() = WIND_DESCS[wind]
    override val additionalLabel: String get() = "Rel. Temperatur:"
    override val additionalDesc: String get() = TEMP_DESCS[temperature]

    override fun save(editor: SharedPreferences.Editor, prefix: String) {
        editor.putInt(RULES + prefix, 0)
        editor.putString(DESC + prefix, description)
        editor.putInt(WIND + prefix, wind)
        editor.putInt(TEMP + prefix, temperature)
        editor.putInt(IMG + prefix, imgId)
        editor.putInt(ROLL + prefix, diceRoll)
        editor.putFloat(MINTEMP + prefix, minTemp.toFloat())
        editor.putFloat(MAXTEMP + prefix, maxTemp.toFloat())
    }

    companion object {
        private val TEMP_DESCS = arrayOf(
            "sehr kalt", "kalt", "kühl", "normal", "warm", "sehr warm", "heiß", "sehr heiß",
        )
        private val WIND_DESCS = arrayOf(
            "windstill", "laues Lüftchen", "leichte Brise", "frische Brise",
            "steife Brise", "Sturm", "starker Sturm", "Orkan",
        )

        private const val DESC = "WEATHER_DESC"
        private const val WIND = "WEATHER_WIND"
        private const val TEMP = "WEATHER_TEMP"
        private const val IMG = "WEATHER_IMG"
        private const val ROLL = "WEATHER_ROLL"
        private const val MINTEMP = "WEATHER_MINTEMP"
        private const val MAXTEMP = "WEATHER_MAXTEMP"

        /** Erzeugt Wetter aus den gewürfelten Werten: [tempRoll] und [windRoll] sind 2W6-artige Würfe, die auf Stufen abgebildet werden. */
        fun fromRolls(
            desc: String, imgId: Int, windRoll: Int, tempRoll: Int, diceRoll: Int, min: Double, max: Double,
        ) = WegeDesMeistersWeather(desc, imgId, windLevel(windRoll), tempLevel(tempRoll), diceRoll, min, max)

        private fun tempLevel(roll: Int) = when (roll) {
            1 -> 0
            2 -> 1
            3, 4 -> 2
            5, 6 -> 3
            7, 8 -> 4
            9 -> 5
            10 -> 6
            11, 12 -> 7
            else -> 3
        }

        private fun windLevel(roll: Int) = when (roll) {
            1, 2, 3 -> 0
            4 -> 1
            5 -> 2
            6 -> 3
            7 -> 4
            8 -> 5
            9, 10 -> 6
            11 -> 7
            else -> 1
        }

        fun load(prefs: SharedPreferences, prefix: String): WegeDesMeistersWeather {
            val img = prefs.getInt(IMG + prefix, 0)
            val weather = WegeDesMeistersWeather(
                description = prefs.getString(DESC + prefix, "") ?: "",
                imgId = img,
                wind = prefs.getInt(WIND + prefix, 0),
                temperature = prefs.getInt(TEMP + prefix, 0),
                diceRoll = prefs.getInt(ROLL + prefix, 0),
                minTemp = prefs.getFloat(MINTEMP + prefix, 10.0f).toDouble(),
                maxTemp = prefs.getFloat(MAXTEMP + prefix, 20.0f).toDouble(),
            )
            // Ressourcen-IDs können sich zwischen App-Versionen ändern; daher neu bestimmen.
            weather.imgId = Climate.getImageId(weather, img)
            return weather
        }
    }
}
