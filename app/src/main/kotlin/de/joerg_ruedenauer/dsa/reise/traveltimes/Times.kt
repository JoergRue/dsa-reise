package de.joerg_ruedenauer.dsa.reise.traveltimes

/**
 * Reisegeschwindigkeit je nach Fortbewegungsart, Gelände, Weg (bzw. Fahrzeug) und Wetter
 * (bzw. Hilfsmittel im Schnee).
 *
 * [terrain], [way] und [weather] sind Indizes in [terrains], [ways] und [weatherChoices];
 * deren Inhalt hängt jeweils von den vorherigen Auswahlen ab. Zu große Indizes werden wie
 * der letzte Eintrag behandelt.
 */
class Times {

    enum class TravelMode {
        Fussmarsch,
        Wanderritt,
        Karren,
        Fuhrwerk,
        Kutsche,
        Schiff,
        Schnee,
    }

    var travelMode = TravelMode.Fussmarsch
    var terrain = 0
    var way = 0
    var weather = 0

    val terrains: Array<String> get() = TERRAINS[travelMode.ordinal]

    val wayLabel: String get() = if (travelMode == TravelMode.Schiff) "Fahrzeug:" else "Weg:"

    val weatherLabel: String get() = if (travelMode == TravelMode.Schnee) "Hilfsmittel:" else "Wetter:"

    val ways: Array<String>
        get() = when (travelMode) {
            TravelMode.Fussmarsch -> when (terrain) {
                0 -> arrayOf(PAVED_ROAD, ROAD, "Weg", "Pfad", CROSS_COUNTRY) // eben, offen
                3 -> arrayOf("Straße / Weg", "Pfad", CROSS_COUNTRY) // Gebirge
                5 -> arrayOf("Weg / Knüppeldamm", "Pfad", CROSS_COUNTRY) // Sumpf
                6 -> arrayOf("Pfad", CROSS_COUNTRY) // Dschungel
                else -> arrayOf(CROSS_COUNTRY)
            }
            TravelMode.Wanderritt -> when (terrain) {
                0 -> arrayOf(PAVED_ROAD, ROAD, "Weg", "Pfad", CROSS_COUNTRY) // eben, offen
                3 -> arrayOf("Straße / Weg", "Pfad", CROSS_COUNTRY) // Gebirge
                4 -> arrayOf("Weg / Knüppeldamm", "Pfad", CROSS_COUNTRY) // Sumpf
                5 -> arrayOf("Pfad", CROSS_COUNTRY) // Dschungel
                else -> arrayOf(CROSS_COUNTRY)
            }
            TravelMode.Schnee -> when (terrain) {
                0 -> arrayOf("Straße", "Weg", CROSS_COUNTRY, "Tiefschnee") // eben, offen
                2 -> arrayOf("Straße / Weg", CROSS_COUNTRY) // Gebirge
                3 -> arrayOf("Straße", "Weg", CROSS_COUNTRY) // hügelig
                4 -> arrayOf("Weg", CROSS_COUNTRY) // Sumpf
                else -> arrayOf(CROSS_COUNTRY) // lichter Wald, Eis
            }
            TravelMode.Schiff -> when (terrain) {
                0 -> arrayOf( // Fluss / See
                    "Kahn stromauf", "Kahn stromab", "Segler stromauf", "Segler stromab",
                    "Galeere stromauf", "Galeere stromab", "Ruderboot",
                )
                else -> arrayOf( // Meer
                    "Lastensegler", "Schnellsegler 12h", "Schnellsegler 24h", "Galeere", "Galeere, eilig", "Kurierdromone",
                )
            }
            TravelMode.Karren, TravelMode.Fuhrwerk, TravelMode.Kutsche -> when (terrain) {
                0 -> arrayOf(PAVED_ROAD, ROAD, "Weg", CROSS_COUNTRY) // eben, offen
                2 -> arrayOf("Straße / Weg") // Gebirge
                3 -> arrayOf("Weg / Knüppeldamm") // Sumpf
                else -> arrayOf(CROSS_COUNTRY) // lichter Wald, Geröllwüste
            }
        }

    val weatherChoices: Array<String>
        get() = when (travelMode) {
            TravelMode.Schnee -> when {
                // eben, lichter Wald, hügelig – sowie Gebirge und Sumpf auf der Straße
                terrain in setOf(0, 1, 3) || (terrain in setOf(2, 4) && way == 0) -> SNOW_TOOLS_WITH_KALESCHKA
                else -> SNOW_TOOLS
            }
            TravelMode.Schiff -> {
                val sailing = if (terrain == 0) way in 2..3 else way in 0..2
                when {
                    terrain == 0 && way <= 1 -> arrayOf("Gut", "Nieselregen", "Schnee", "Dauerregen") // Flusskahn
                    sailing -> SAILING_WEATHER
                    else -> ROWING_WEATHER
                }
            }
            else -> landWeatherChoices()
        }

    private fun landWeatherChoices(): Array<String> {
        val crossCountry = when (travelMode) {
            TravelMode.Fussmarsch -> (terrain == 0 && way == 4) || (terrain == 3 && way == 2) || (terrain == 4 && way == 0)
            TravelMode.Wanderritt -> (terrain == 0 && way == 4) || (terrain == 3 && way == 2)
            TravelMode.Karren, TravelMode.Fuhrwerk, TravelMode.Kutsche -> terrain == 0 && way == 3
            else -> false
        }
        if (crossCountry) return arrayOf(DRY, WET, SNOWY, "Tiefschnee")
        when (travelMode) {
            TravelMode.Fussmarsch -> when (terrain) {
                6, 7 -> return arrayOf("Wie immer") // Dschungel
                8, 9 -> return arrayOf(DRY) // Wüste
                10 -> return arrayOf("Egal") // Gletscher / Eis
            }
            TravelMode.Wanderritt -> when (terrain) {
                5, 6 -> return arrayOf("Wie immer") // Dschungel
                7, 8 -> return arrayOf(DRY) // Wüste
                9 -> return arrayOf("Egal") // Gletscher / Eis
            }
            TravelMode.Karren, TravelMode.Fuhrwerk, TravelMode.Kutsche ->
                if (terrain == 4) return arrayOf(DRY) // Geröllwüste
            else -> Unit
        }
        return arrayOf(DRY, WET, SNOWY)
    }

    fun calcTimeForWay(miles: Int): Double = miles / milesPerDay

    val milesPerDay: Double
        get() = when (travelMode) {
            TravelMode.Schiff -> shipMilesPerDay()
            TravelMode.Schnee -> snowMilesPerDay()
            TravelMode.Fussmarsch -> footMilesPerDay()
            TravelMode.Wanderritt -> rideMilesPerDay()
            TravelMode.Karren -> vehicleMilesPerDay(
                paved = byWeather(27.5, 27.5, 20.0), road = byWeather(25.0, 20.0), track = byWeather(20.0, 15.0),
                crossCountry = byWeather(12.0, 9.0, 8.0, 4.0),
                mountains = byWeather(5.0, 3.0), swamp = byWeather(12.5, 7.0), desert = 15.0,
            )
            TravelMode.Fuhrwerk -> vehicleMilesPerDay(
                paved = byWeather(36.0, 36.0, 24.0), road = byWeather(30.0, 24.0), track = byWeather(24.0, 18.0),
                crossCountry = byWeather(18.0, 12.0, 10.0, 4.0),
                mountains = byWeather(6.0, 3.0), swamp = byWeather(15.0, 8.0), desert = 18.0,
            )
            TravelMode.Kutsche -> vehicleMilesPerDay(
                paved = byWeather(60.0, 60.0, 36.0), road = byWeather(50.0, 36.0), track = byWeather(40.0, 30.0),
                crossCountry = byWeather(18.0, 12.0, 10.0, 4.0),
                mountains = byWeather(10.0, 4.0), swamp = byWeather(18.0, 8.0), desert = 21.0,
            )
        }

    /** Wert für den aktuellen [weather]-Index; der letzte Wert gilt für alle größeren Indizes. */
    private fun byWeather(vararg values: Double): Double = values[weather.coerceIn(0, values.size - 1)]

    /** Wert für den aktuellen [way]-Index; der letzte Wert gilt für alle größeren Indizes. */
    private fun <T> byWay(vararg values: T): T = values[way.coerceIn(0, values.size - 1)]

    private fun shipMilesPerDay(): Double {
        // Faktoren je Wetter: Kähne, Segelschiffe und Ruderschiffe
        val barge = byWeather(1.0, 0.9, 0.9, 0.7)
        val sail = byWeather(1.0, 0.05, 0.6, 0.2, 1.1, 0.9, 0.9, 0.7)
        val oar = byWeather(1.0, 0.8, 0.9, 0.9, 0.7)
        return if (terrain == 0) {
            // Fluss: Kahn auf/ab, Segler auf/ab, Galeere auf/ab, Ruderboot
            byWay(20 * barge, 40 * barge, 30 * sail, 60 * sail, 35 * oar, 75 * oar, 25 * oar)
        } else {
            // Meer: Lastensegler, Schnellsegler 12h/24h, Galeere, Galeere eilig, Kurierdromone
            byWay(120 * sail, 140 * sail, 250 * sail, 70 * oar, 100 * oar, 200 * oar)
        }
    }

    /** Hilfsmittel: Kaleschka, Dachsschlitten, Hundeschlitten, Skier, Schneeschuhe (ohne Kaleschka abseits der Wege). */
    private fun snowMilesPerDay(): Double = when (terrain) {
        0 -> byWay( // eben, offen: Straße, Weg, querfeldein, Tiefschnee
            byWeather(42.0, 20.0, 30.0, 18.0, 15.0),
            byWeather(35.0, 20.0, 30.0, 18.0, 15.0),
            byWeather(20.0, 20.0, 30.0, 18.0, 15.0),
            byWeather(10.0, 20.0, 30.0, 18.0, 15.0),
        )
        1 -> byWeather(8.0, 8.0, 8.0, 18.0, 15.0) // lichter Wald
        2 -> byWay( // Gebirge: Weg, querfeldein
            byWeather(6.0, 5.0, 5.0, 6.0, 6.0),
            byWeather(5.0, 5.0, 6.0, 6.0),
        )
        3 -> byWay( // hügelig: Straße, Weg, querfeldein
            byWeather(42.0, 20.0, 30.0, 12.0, 12.0),
            byWeather(35.0, 20.0, 30.0, 12.0, 12.0),
            byWeather(20.0, 20.0, 30.0, 12.0, 12.0),
        )
        4 -> byWay( // Sumpf: Weg, querfeldein
            byWeather(10.0, 20.0, 30.0, 18.0, 15.0),
            byWeather(20.0, 30.0, 18.0, 15.0),
        )
        else -> byWeather(5.0, 5.0, 6.0, 6.0) // Eis
    }

    private fun footMilesPerDay(): Double = when (terrain) {
        0 -> byWay( // eben, offen: gepflastert, Straße, Weg, Pfad, querfeldein
            byWeather(33.0, 33.0, 25.0), // Pflaster wird nicht matschig
            byWeather(30.0, 25.0),
            byWeather(24.0, 20.0),
            byWeather(24.0, 20.0),
            byWeather(21.0, 18.0, 12.0, 6.0),
        )
        1 -> byWeather(18.0, 18.0, 12.0) // lichter Wald, nur querfeldein
        2 -> byWeather(12.0, 12.0, 9.0) // dichter Wald, nur querfeldein
        3 -> byWay( // Gebirge: Weg, Pfad, querfeldein
            byWeather(12.0, 8.0),
            byWeather(9.0, 6.0),
            byWeather(6.0, 4.0, 4.0, 2.0),
        )
        4 -> byWeather(2.0, 1.5, 1.5, 1.0) // Hochgebirge, nur querfeldein
        5 -> byWay(byWeather(15.0, 10.0), byWeather(9.0, 6.0), byWeather(3.0, 2.0)) // Sumpf
        6 -> byWay(12.0, 5.0) // Dschungel: Pfad, querfeldein; Wetter immer gleich
        7 -> 2.0 // Dschungel, bergig
        8 -> 18.0 // Geröllwüste
        9 -> 15.0 // Sandwüste
        else -> 3.0 // Gletscher / Eis
    }

    private fun rideMilesPerDay(): Double = when (terrain) {
        0 -> byWay( // eben, offen: gepflastert, Straße, Weg, Pfad, querfeldein
            byWeather(39.0, 39.0, 28.0),
            byWeather(35.0, 28.0),
            byWeather(28.0, 22.0),
            byWeather(28.0, 22.0),
            byWeather(23.0, 18.0, 12.0, 6.0),
        )
        1 -> byWeather(18.0, 18.0, 12.0) // lichter Wald
        2 -> byWeather(12.0, 12.0, 9.0) // dichter Wald
        3 -> byWay( // Gebirge: Weg, Pfad, querfeldein
            byWeather(12.0, 8.0),
            byWeather(7.0, 5.0),
            byWeather(3.0, 2.0, 2.0, 1.0),
        )
        4 -> byWay(byWeather(15.0, 10.0), byWeather(9.0, 6.0), byWeather(3.0, 2.0)) // Sumpf
        5 -> byWay(12.0, 4.0) // Dschungel: Pfad, querfeldein
        6 -> 1.0 // Dschungel, bergig
        7 -> 21.0 // Geröllwüste
        8 -> 18.0 // Sandwüste
        else -> 1.0 // Gletscher / Eis
    }

    /** Karren, Fuhrwerk, Kutsche: Gelände eben/offen, lichter Wald, Gebirge, Sumpf, Geröllwüste. */
    private fun vehicleMilesPerDay(
        paved: Double,
        road: Double,
        track: Double,
        crossCountry: Double,
        mountains: Double,
        swamp: Double,
        desert: Double,
    ): Double = when (terrain) {
        0 -> byWay(paved, road, track, crossCountry)
        1 -> byWeather(8.0, 8.0, 6.0) // lichter Wald, nur querfeldein
        2 -> mountains // nur auf Wegen
        3 -> swamp // nur auf Wegen
        else -> desert // immer trocken, keine Wege
    }

    private companion object {
        const val PAVED_ROAD = "Straße, gepflastert"
        const val ROAD = "Straße, normal"
        const val CROSS_COUNTRY = "Querfeldein"
        const val DRY = "Trocken"
        const val WET = "Nass / Regen"
        const val SNOWY = "Verschneit"

        val SNOW_TOOLS_WITH_KALESCHKA = arrayOf("Kaleschka", "Dachsschlitten", "Hundeschlitten", "Skier", "Schneeschuhe")
        val SNOW_TOOLS = arrayOf("Dachsschlitten", "Hundeschlitten", "Skier", "Schneeschuhe")
        val SAILING_WEATHER = arrayOf(
            "Guter Wind", "Flaute", "Schwacher Wind", "Gegenwind", "Starker Wind", "Nieselregen", "Schnee", "Dauerregen",
        )
        val ROWING_WEATHER = arrayOf("Gut", "Starker Wind", "Nieselregen", "Schnee", "Dauerregen")

        /** Gelände je [TravelMode] (gleiche Reihenfolge wie die Enum-Werte). */
        val TERRAINS = arrayOf(
            arrayOf( // Fussmarsch
                "Eben, offen", "Lichter Wald", "Dichter Wald", "Gebirge", "Hochgebirge", "Sumpf",
                "Dschungel", "Dschungel, bergig", "Geröllwüste", "Sandwüste", "Gletscher / Eis",
            ),
            arrayOf( // Wanderritt
                "Eben, offen", "Lichter Wald", "Dichter Wald", "Gebirge", "Sumpf",
                "Dschungel", "Dschungel, bergig", "Geröllwüste", "Sandwüste", "Gletscher / Eis",
            ),
            arrayOf("Eben, offen", "Lichter Wald", "Gebirge", "Sumpf", "Geröllwüste"), // Karren
            arrayOf("Eben, offen", "Lichter Wald", "Gebirge", "Sumpf", "Geröllwüste"), // Fuhrwerk
            arrayOf("Eben, offen", "Lichter Wald", "Gebirge", "Sumpf", "Geröllwüste"), // Kutsche
            arrayOf("Fluss / See", "Meer"), // Schiff
            arrayOf("Eben, offen", "Lichter Wald", "Gebirge", "Hügelig", "Sumpf", "Gletscher / Eis"), // Schnee
        )
    }
}
