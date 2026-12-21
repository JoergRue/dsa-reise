package de.joerg_ruedenauer.dsa.reise.weather

import de.joerg_ruedenauer.dsa.util.Dice
import dsa.suite.reise.R
import kotlin.math.abs

/** Klimaregeln aus „Wege des Meisters" (Wettertabellen nach irdischen Referenzorten). */
internal class WegeDesMeistersClimate : Climate() {

    enum class Zones {
        EwigesEis,
        Tundra,
        Taiga,
        Gemaessigt,
        Subtropisch,
        Wueste,
        Tropen,
    }

    override val titles = arrayOf(
        "Ewiges Eis",
        "Tundra",
        "Taiga / Gemäßigt Kalt",
        "Gemäßigtes Klima",
        "Subtropisches Klima",
        "Wüste",
        "Tropen",
    )

    override val defaultZoneIndex: Int get() = Zones.Gemaessigt.ordinal

    override fun doRollWeather(zone: Int, month: Int): Weather =
        climateZone(Zones.entries[zone], month).rollWeather(month)

    override fun doGetImageId(weather: Weather, defaultId: Int): Int =
        if (weather is WegeDesMeistersWeather) {
            namesToImages(weather.maxTemp)[weather.description] ?: defaultId
        } else {
            defaultId
        }

    override fun doChangeWeather(oldWeather: Weather, zone: Int, month: Int): Weather {
        if (oldWeather !is WegeDesMeistersWeather) return doRollWeather(zone, month)
        return when (Dice.roll(6)) {
            4 -> {
                // Zwei neue Würfe; das dem bisherigen Wetter ähnlichere gewinnt.
                val newWeather1 = doRollWeather(zone, month) as WegeDesMeistersWeather
                val newWeather2 = doRollWeather(zone, month) as WegeDesMeistersWeather
                when {
                    newWeather1.description == oldWeather.description -> newWeather1
                    newWeather2.description == oldWeather.description -> newWeather2
                    else -> {
                        val dist1 = abs(oldWeather.diceRoll - newWeather1.diceRoll)
                        val dist2 = abs(oldWeather.diceRoll - newWeather2.diceRoll)
                        if (dist1 < dist2) newWeather1 else newWeather2
                    }
                }
            }
            5, 6 -> doRollWeather(zone, month)
            else -> oldWeather
        }
    }

    companion object {
        val DESCS = arrayOf(
            /*  0 */ "klar",
            /*  1 */ "bedeckt",
            /*  2 */ "bedeckt, leichter Schneefall",
            /*  3 */ "bedeckt, stetiger Schneefall",
            /*  4 */ "heftiger Schneefall",
            /*  5 */ "bedeckt, leichter Niederschlag",
            /*  6 */ "bedeckt, stetiger Niederschlag",
            /*  7 */ "stürmisch",
            /*  8 */ "bedeckt, starker Niederschlag",
            /*  9 */ "starker Dauerregen",
            /* 10 */ "neblig",
            /* 11 */ "Wolkenbruch",
            /* 12 */ "schwül, dunstig",
            /* 13 */ "einzelne Wolken",
        )

        /** Bilder je Beschreibung über dem Gefrierpunkt. */
        private val NAMES_TO_IMAGES_POS: Map<String, Int> by lazy {
            imageMap(
                R.drawable.klar, R.drawable.bedeckt, R.drawable.leichterschnee, R.drawable.schnee, R.drawable.schnee,
                R.drawable.leichterregen, R.drawable.regen, R.drawable.sturm, R.drawable.regen, R.drawable.regen,
                R.drawable.nebel, R.drawable.sturm, R.drawable.wenigwolken, R.drawable.wenigwolken,
            )
        }

        /** Bilder je Beschreibung unter dem Gefrierpunkt (Niederschlag als Schnee). */
        private val NAMES_TO_IMAGES_NEG: Map<String, Int> by lazy {
            imageMap(
                R.drawable.klar, R.drawable.bedeckt, R.drawable.leichterschnee, R.drawable.schnee, R.drawable.schnee,
                R.drawable.leichterschnee, R.drawable.schnee, R.drawable.sturm, R.drawable.schnee, R.drawable.regen,
                R.drawable.nebel, R.drawable.sturm, R.drawable.wenigwolken, R.drawable.wenigwolken,
            )
        }

        private fun imageMap(vararg images: Int): Map<String, Int> {
            check(images.size == DESCS.size)
            return DESCS.indices.associate { DESCS[it] to images[it] }
        }

        fun namesToImages(maxTemp: Double): Map<String, Int> =
            if (maxTemp >= 0) NAMES_TO_IMAGES_POS else NAMES_TO_IMAGES_NEG

        /** Klimazonen, Index = [Zones]. */
        private val CLIMATES: Array<WdMClimateZone> by lazy {
            arrayOf(
            // EwigesEis
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4), intArrayOf(5, 6, 7, 8, 9, 10, 11, 12), intArrayOf(13, 14, 15), intArrayOf(16, 17, 18), intArrayOf(19, 20)),
                maxTemps = doubleArrayOf(3.0, 3.0, 1.0, -3.0, -6.0, -7.0, -7.0, -6.0, -3.0, 0.0, 1.0, 3.0, 3.0), // Esperanza, Antarktis (Praios = Januar)
                minTemps = doubleArrayOf(-2.0, -3.0, -6.0, -11.0, -13.0, -15.0, -15.0, -15.0, -11.0, -7.0, -5.0, -2.0, -2.0),
                probs2 = null,
                months2 = null,
                descs = intArrayOf(0, 1, 2, 3, 4),
                winds = intArrayOf(2, 1, 2, 3, 5),
                temps = intArrayOf(0, 1, 1, 1, 0),
            ),
            // Tundra
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6), intArrayOf(7, 8, 9, 10, 11, 12), intArrayOf(13, 14, 15, 16), intArrayOf(17, 18, 19), intArrayOf(20)),
                maxTemps = doubleArrayOf(11.6, 10.8, 7.1, 1.9, -1.1, -3.4, -4.6, -4.8, -4.6, -0.3, 4.6, 8.7, 11.6), // Nuuk, Grönland
                minTemps = doubleArrayOf(4.5, 4.5, 2.1, -2.5, -6.1, -9.0, -10.5, -11.1, -10.8, -6.0, -0.8, 2.0, 4.5),
                probs2 = null,
                months2 = null,
                descs = intArrayOf(0, 1, 5, 6, 7),
                winds = intArrayOf(2, 1, 2, 3, 5),
                temps = intArrayOf(0, 1, 1, 1, 0),
            ),
            // Taiga
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6, 7, 8), intArrayOf(9, 10), intArrayOf(11, 12, 13), intArrayOf(14, 15), intArrayOf(16, 17, 18, 19, 20)),
                maxTemps = doubleArrayOf(21.3, 20.0, 15.1, 10.0, 4.6, 1.3, -0.5, -0.6, 2.9, 8.2, 15.0, 20.0, 21.3), // Göteborg, Schweden
                minTemps = doubleArrayOf(13.0, 12.4, 8.9, 5.2, 0.7, -3.1, -4.8, -5.3, -2.8, 0.8, 5.8, 10.8, 13.0),
                probs2 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6), intArrayOf(7, 8, 9, 10, 11, 12), intArrayOf(13, 14, 15), intArrayOf(16, 17, 18), intArrayOf(19, 20)),
                months2 = intArrayOf(3, 4, 5, 6, 7, 8, 9, 10, 11),
                descs = intArrayOf(0, 1, 5, 8, 9),
                winds = intArrayOf(2, 1, 2, 3, 5),
                temps = intArrayOf(3, 2, 1, 0, 0),
            ),
            // Gemaessigt
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6, 7), intArrayOf(8, 9, 10, 11, 12), intArrayOf(), intArrayOf(13, 14, 15), intArrayOf(16, 17, 18), intArrayOf(19, 20)),
                maxTemps = doubleArrayOf(22.3, 22.4, 19.1, 14.6, 8.5, 5.2, 4.2, 5.6, 8.9, 13.1, 17.8, 20.8, 22.3), // Essen, Deutschland
                minTemps = doubleArrayOf(13.4, 13.4, 11.1, 8.0, 3.7, 1.1, -0.2, 0.2, 2.4, 4.9, 8.8, 11.8, 13.4),
                probs2 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6), intArrayOf(7, 8), intArrayOf(9, 10), intArrayOf(11, 12, 13, 14), intArrayOf(15, 16, 17), intArrayOf(18, 19, 20)),
                months2 = intArrayOf(3, 4, 5, 9, 10, 11),
                descs = intArrayOf(0, 1, 10, 5, 8, 11),
                winds = intArrayOf(2, 1, 0, 2, 3, 5),
                temps = intArrayOf(4, 3, 1, 2, 0, 1),
            ),
            // Subtropisch
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6), intArrayOf(7), intArrayOf(8, 9, 10, 11, 12), intArrayOf(13, 14, 15, 16), intArrayOf(17, 18, 19), intArrayOf(20)),
                maxTemps = doubleArrayOf(32.4, 32.2, 30.7, 29.9, 29.4, 29.0, 29.4, 30.3, 31.0, 31.4, 31.7, 31.9, 32.4), // Daressalam, Tansania (Praios = Februar)
                minTemps = doubleArrayOf(23.1, 22.7, 22.7, 21.4, 19.5, 18.7, 18.5, 18.7, 20.0, 21.4, 22.8, 23.3, 23.1),
                probs2 = arrayOf(intArrayOf(1, 2), intArrayOf(3, 4, 5, 6, 7), intArrayOf(), intArrayOf(8, 9, 10, 11), intArrayOf(12, 13, 14, 15, 16, 17), intArrayOf(18, 19, 20)),
                months2 = intArrayOf(2, 3, 8, 9),
                descs = intArrayOf(0, 12, 1, 5, 8, 9),
                winds = intArrayOf(1, 0, 1, 2, 3, 5),
                temps = intArrayOf(6, 6, 1, 3, 2, 2),
            ),
            // Wueste
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16), intArrayOf(17, 18), intArrayOf(19), intArrayOf(20)),
                maxTemps = doubleArrayOf(44.6, 43.9, 40.2, 34.0, 27.2, 22.0, 21.6, 25.1, 28.6, 33.3, 38.0, 43.4, 44.6), // In Salah, Algerien
                minTemps = doubleArrayOf(29.0, 28.6, 25.7, 19.6, 13.0, 7.8, 7.0, 9.9, 13.2, 17.1, 22.0, 27.5, 29.0),
                probs2 = null,
                months2 = null,
                descs = intArrayOf(0, 13, 1, 8),
                winds = intArrayOf(0, 1, 2, 5),
                temps = intArrayOf(6, 4, 3, 2),
            ),
            // Tropen
            WdMClimateZone(
                probs1 = arrayOf(intArrayOf(1, 2, 3, 4), intArrayOf(5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15), intArrayOf(16, 17, 18, 19), intArrayOf(20), intArrayOf()),
                maxTemps = doubleArrayOf(27.6, 28.8, 30.2, 29.9, 29.5, 29.6, 30.0, 30.8, 31.2, 31.2, 30.6, 28.5, 27.6), // Kinshasa, Kongo
                minTemps = doubleArrayOf(17.7, 19.0, 20.4, 21.4, 21.4, 21.6, 21.6, 21.6, 21.9, 21.5, 21.8, 19.2, 17.7),
                probs2 = arrayOf(intArrayOf(1, 2), intArrayOf(3, 4, 5, 6), intArrayOf(7, 8), intArrayOf(9, 10, 11, 12, 13, 14), intArrayOf(15, 16, 17, 18, 19, 20)),
                months2 = intArrayOf(2, 3, 8, 9),
                descs = intArrayOf(0, 12, 1, 5, 8),
                winds = intArrayOf(1, 0, 2, 2, 5),
                temps = intArrayOf(5, 5, 3, 2, 2),
            ),
            )
        }

        private fun climateZone(zone: Zones, month: Int): WdMClimateZone {
            // Im Winter (Monate 6 bis 8) gilt für gemäßigtes Klima die Tabelle der Taiga.
            val effective = if (zone == Zones.Gemaessigt && month in 6..8) Zones.Taiga else zone
            return CLIMATES[effective.ordinal]
        }
    }
}

/**
 * Wettertabelle einer Klimazone. [probs1] ordnet jedem W20-Wurf eine Zeile zu (mit Beschreibung [descs],
 * Wind- und Temperaturmodifikator [winds]/[temps]); in den Monaten [months2] gilt stattdessen [probs2].
 * [maxTemps]/[minTemps] sind die Monatsmittel (13 Werte, Index = Monat - 1).
 */
internal class WdMClimateZone(
    private val probs1: Array<IntArray>,
    private val maxTemps: DoubleArray,
    private val minTemps: DoubleArray,
    private val probs2: Array<IntArray>?,
    private val months2: IntArray?,
    private val descs: IntArray,
    private val winds: IntArray,
    private val temps: IntArray,
) {
    init {
        require(probs2 == null || probs2.size == probs1.size) { "Wrong number of second probs!" }
        require(maxTemps.size == 13) { "Wrong number of max temps!" }
        require(minTemps.size == 13) { "Wrong number of min temps!" }
        require(descs.size == probs1.size) { "Wrong number of descs!" }
        require(winds.size == probs1.size) { "Wrong number of winds!" }
        require(temps.size == probs1.size) { "Wrong number of temps!" }
    }

    fun rollWeather(month: Int): Weather {
        val probs = if (probs2 != null && months2 != null && month in months2) probs2 else probs1
        val roll = Dice.roll(20)
        val index = probs.indexOfFirst { roll in it }.coerceAtLeast(0)
        val wind = Dice.roll(6) + winds[index]
        val temp = Dice.roll(6) + temps[index]
        val tempVar = (Dice.roll(20) - 10) / 10.0
        val tempChange = tempVar + when (temp) {
            1 -> -8.0
            2 -> -5.0
            3, 4 -> -2.5
            7, 8 -> 2.5
            9 -> 5.0
            10 -> 7.5
            11, 12 -> 10.0
            else -> 0.0
        }
        val maxTemp = maxTemps[month - 1] + tempChange
        var desc = WegeDesMeistersClimate.DESCS[descs[index]]
        if (descs[index] == 9 /* starker Dauerregen */ && maxTemp < 0) {
            desc = WegeDesMeistersClimate.DESCS[4] // heftiger Schneefall
        }
        val imgId = WegeDesMeistersClimate.namesToImages(maxTemp).getValue(desc)
        return WegeDesMeistersWeather.fromRolls(desc, imgId, wind, temp, roll, minTemps[month - 1] + tempChange, maxTemp)
    }
}
