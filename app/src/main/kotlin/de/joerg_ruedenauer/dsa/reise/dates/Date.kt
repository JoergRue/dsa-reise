package de.joerg_ruedenauer.dsa.reise.dates

/**
 * Ein Datum im Zwölfgötter-Kalender (Bosparans Fall): 12 Monate zu 30 Tagen
 * und 5 Namenlose Tage als 13. Monat.
 */
class Date(var day: Int, var month: Int, var year: Int) {

    fun copy() = Date(day, month, year)

    fun inc() {
        ++day
        if (day == 31 || (day == 6 && month == 13)) {
            day = 1
            ++month
            if (month == 14) {
                month = 1
                ++year
            }
        }
    }

    fun dec() {
        --day
        if (day == 0) {
            --month
            if (month == 0) {
                month = 13
                --year
            }
            day = if (month == 13) 5 else 30
        }
    }

    override fun toString() = "$day.$month.$year"
}
