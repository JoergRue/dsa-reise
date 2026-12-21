package de.joerg_ruedenauer.dsa.reise.weather

import de.joerg_ruedenauer.dsa.util.Dice
import dsa.suite.reise.R

/** Klimaregeln aus „Wege des Entdeckers". */
internal class WegeDesEntdeckersClimate : Climate() {

    enum class Zones {
        EwigesEis,
        EhernesSchwert,
        HoherNorden,
        TundraTaiga,
        BornlandThorwal,
        StreitendeReiche,
        ZentralesMittelreich,
        NoerdlichesHorasreich,
        AlmadaAranien,
        Rashtulswall,
        SuedlichesHorasreich,
        ReichDerErstenSonne,
        Khom,
        EchsensuempfeMeridiana,
        AltoumSuedmeer,
    }

    override val titles = arrayOf(
        "Ewiges Eis",
        "Ehernes Schwert",
        "Hoher Norden",
        "Tundra und Taiga",
        "Bornland, Thorwal",
        "Streitende Königreiche",
        "Zentrales Mittelreich",
        "Nördliches Horasreich",
        "Almada, Aranien",
        "Rashtulswall",
        "Südliches Horasreich",
        "Reich der Ersten Sonne",
        "Khôm",
        "Echsensümpfe, Meridiana",
        "Altoum, Südmeer",
    )

    override val defaultZoneIndex: Int get() = Zones.ZentralesMittelreich.ordinal

    private class MinMaxTemp(val min: Int, val max: Int)

    override fun doRollWeather(zone: Int, month: Int): Weather {
        val clouds = calcClouds(zone)
        val wind = calcWind(month)
        val temp = calcMinMaxTemp(zone, month, clouds, wind)
        val precipitation = calcPrecipitation(clouds, wind, temp.max)
        val imgId = calcImgId(clouds, wind, precipitation)
        return WegeDesEntdeckersWeather(clouds, wind, precipitation, imgId, temp.min.toDouble(), temp.max.toDouble())
    }

    override fun doChangeWeather(oldWeather: Weather, zone: Int, month: Int): Weather {
        if (oldWeather !is WegeDesEntdeckersWeather) return doRollWeather(zone, month)
        val w = oldWeather
        fun wind(base: WegeDesEntdeckersWeather, t: Boolean) = changeWind(base, zone, month, t)
        fun prec(base: WegeDesEntdeckersWeather, t: Boolean) = changePrec(base, zone, month, t)
        fun cloud(base: WegeDesEntdeckersWeather, t: Boolean) = changeCloud(base, zone, month, t)
        return when (month) {
            // Sommer / Winter
            1, 2, 6, 7, 8, 12, 13 -> when (Dice.roll(20)) {
                10 -> wind(w, false)
                11 -> changeTemp(w, zone, month)
                12 -> prec(w, false)
                13 -> prec(cloud(w, false), false)
                14 -> wind(w, true)
                15 -> prec(wind(w, false), false)
                16 -> prec(w, true)
                17 -> prec(wind(w, true), true)
                18 -> prec(cloud(w, true), true)
                19 -> prec(wind(cloud(w, false), false), false)
                20 -> doRollWeather(zone, month)
                else -> oldWeather
            }
            // Frühling / Herbst
            else -> when (Dice.roll(20)) {
                5 -> wind(w, false)
                6 -> changeTemp(w, zone, month)
                7 -> prec(w, false)
                8, 9 -> prec(cloud(w, false), false)
                10, 11 -> wind(w, true)
                12, 13 -> prec(wind(w, false), false)
                14, 15 -> prec(w, true)
                16 -> prec(wind(w, true), true)
                17 -> prec(cloud(w, true), true)
                18 -> prec(wind(cloud(w, false), false), false)
                19, 20 -> doRollWeather(zone, month)
                else -> oldWeather
            }
        }
    }

    override fun doGetImageId(weather: Weather, defaultId: Int): Int =
        if (weather is WegeDesEntdeckersWeather) {
            calcImgId(weather.clouds, weather.wind, weather.precipitation)
        } else {
            defaultId
        }

    private fun keptTemp(weather: WegeDesEntdeckersWeather) =
        MinMaxTemp(weather.minTemp.toInt(), weather.maxTemp.toInt())

    private fun changeCloud(old: WegeDesEntdeckersWeather, zone: Int, month: Int, changeTemp: Boolean): WegeDesEntdeckersWeather {
        val newClouds = calcClouds(zone)
        val temp = if (changeTemp) calcMinMaxTemp(zone, month, newClouds, old.wind) else keptTemp(old)
        return WegeDesEntdeckersWeather(
            newClouds, old.wind, old.precipitation,
            calcImgId(newClouds, old.wind, old.precipitation), temp.min.toDouble(), temp.max.toDouble(),
        )
    }

    private fun changeWind(old: WegeDesEntdeckersWeather, zone: Int, month: Int, changeTemp: Boolean): WegeDesEntdeckersWeather {
        val newWind = calcWind(month)
        val temp = if (changeTemp) calcMinMaxTemp(zone, month, old.clouds, newWind) else keptTemp(old)
        return WegeDesEntdeckersWeather(
            old.clouds, newWind, old.precipitation,
            calcImgId(old.clouds, newWind, old.precipitation), temp.min.toDouble(), temp.max.toDouble(),
        )
    }

    private fun changeTemp(old: WegeDesEntdeckersWeather, zone: Int, month: Int): WegeDesEntdeckersWeather {
        val temp = calcMinMaxTemp(zone, month, old.clouds, old.wind)
        return WegeDesEntdeckersWeather(
            old.clouds, old.wind, old.precipitation, old.imgId, temp.min.toDouble(), temp.max.toDouble(),
        )
    }

    private fun changePrec(old: WegeDesEntdeckersWeather, zone: Int, month: Int, changeTemp: Boolean): WegeDesEntdeckersWeather {
        val temp = if (changeTemp) calcMinMaxTemp(zone, month, old.clouds, old.wind) else keptTemp(old)
        val newPrec = calcPrecipitation(old.clouds, old.wind, temp.max)
        return WegeDesEntdeckersWeather(
            old.clouds, old.wind, newPrec,
            calcImgId(old.clouds, old.wind, newPrec), temp.min.toDouble(), temp.max.toDouble(),
        )
    }

    private fun calcImgId(clouds: Int, wind: Int, precipitation: Int): Int {
        if (clouds == 0) return R.drawable.klar
        return when (precipitation) {
            0 -> if (clouds == 1) R.drawable.wenigwolken else R.drawable.bedeckt
            1 -> R.drawable.leichterregen
            2, 3 -> if (wind == 6) R.drawable.sturm else R.drawable.regen
            4 -> R.drawable.leichterschnee
            else -> if (wind == 6) R.drawable.sturm else R.drawable.schnee
        }
    }

    private fun calcMinMaxTemp(zone: Int, month: Int, clouds: Int, wind: Int): MinMaxTemp {
        var maxTemp = getMaxTemp(zone, month)
        var minTemp = maxTemp - Dice.roll(20) - 5
        when (clouds) {
            0 -> maxTemp += 10
            1 -> {
                maxTemp += 5
                minTemp -= 5
            }
            3 -> {
                maxTemp -= 5
                minTemp += 5
            }
        }
        val windChange = when (wind) {
            0 -> 4
            1 -> 2
            4 -> -2
            5 -> -4
            6 -> -6
            else -> 0
        }
        maxTemp += windChange
        minTemp += windChange
        if (minTemp > maxTemp) minTemp = maxTemp // möglich bei clouds == 3
        return MinMaxTemp(minTemp, maxTemp)
    }

    private fun calcPrecipitation(clouds: Int, wind: Int, maxTemp: Int): Int {
        val noPrecipitationAbove = when (clouds) {
            0 -> return 0
            1 -> 1
            2 -> 4
            else -> 10
        }
        if (Dice.roll(20) > noPrecipitationAbove) return 0
        // Es gibt Niederschlag. Welche Art?
        val precRoll = Dice.roll(20)
        val (lightBound, heavyBound) = PRECIPITATION_BOUNDS[wind]
        var prec = when {
            precRoll <= lightBound -> 1
            precRoll <= heavyBound -> 2
            else -> 3
        }
        if (maxTemp < 0) prec += 3
        return prec
    }

    private fun getMaxTemp(zone: Int, month: Int): Int = when (month) {
        1, 2, 12, 13 -> MAX_TEMPS[zone][0] // Sommer
        6, 7, 8 -> MAX_TEMPS[zone][2] // Winter
        else -> MAX_TEMPS[zone][1] // Frühling, Herbst
    }

    private fun calcWind(month: Int): Int {
        val roll = Dice.roll(20)
        return when (month) {
            // Herbst
            3, 4, 5 -> when (roll) {
                in 1..3 -> 0
                in 4..5 -> 1
                in 6..7 -> 2
                in 8..10 -> 3
                in 11..14 -> 4
                in 15..18 -> 5
                else -> 6
            }
            else -> when (roll) {
                in 1..4 -> 0
                in 5..7 -> 1
                in 8..10 -> 2
                in 11..13 -> 3
                in 14..16 -> 4
                in 17..19 -> 5
                else -> 6
            }
        }
    }

    private fun calcClouds(zone: Int): Int {
        val roll = Dice.roll(20)
        return if (zone == Zones.Khom.ordinal) {
            when (roll) {
                17, 18 -> 1
                19 -> 2
                20 -> 3
                else -> 0
            }
        } else {
            when (roll) {
                in 1..4 -> 0
                in 5..10 -> 1
                in 11..16 -> 2
                else -> 3
            }
        }
    }

    private companion object {
        /** Je Windstufe: bis zur ersten Grenze leichter, bis zur zweiten mittlerer, darüber starker Niederschlag. */
        val PRECIPITATION_BOUNDS = arrayOf(
            12 to 19,
            9 to 18,
            7 to 17,
            5 to 16,
            3 to 15,
            2 to 13,
            1 to 10,
        )

        /** Höchsttemperaturen je Zone für Sommer, Frühling/Herbst, Winter. */
        val MAX_TEMPS = arrayOf(
            intArrayOf(-20, -30, -40),
            intArrayOf(-10, -20, -30),
            intArrayOf(0, -10, -20),
            intArrayOf(5, 0, -5),
            intArrayOf(10, 3, -5),
            intArrayOf(10, 5, 0),
            intArrayOf(15, 10, 5),
            intArrayOf(20, 15, 10),
            intArrayOf(20, 15, 10),
            intArrayOf(5, 0, -10),
            intArrayOf(25, 20, 15),
            intArrayOf(25, 20, 15),
            intArrayOf(40, 35, 30),
            intArrayOf(30, 25, 20),
            intArrayOf(35, 30, 25),
        )
    }
}
