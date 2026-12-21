package de.joerg_ruedenauer.dsa.reise.dates

import kotlin.math.abs

/** Darstellung eines BF-Datums in einer anderen Zeitrechnung. */
abstract class DateCalc protected constructor(protected val date: Date) {

    enum class Calculations(val title: String, val standardName: String, val hasYearZero: Boolean, val standardOffset: Int) {
        BF("BF", "BF", true, 0),
        Hal("Hal", "Hal", true, 993),
        Horas("Horas", "Horas", false, -1492),
        AlAnfa("Al'Anfa", "GE", false, 685),
        Novadis("Novadis", "", false, 0),
        NostriaAndergast("Nostria / Andergast", "d.U.", true, -854),
        Thorwal("Thorwal", "", false, 0),
        Gjalsker("Gjalskerland", "", false, 0),
        Amazonen("Amazonen", "Kurkum", true, 415),
    }

    /** Zeitrechnungen, in denen ein Datum eingegeben werden kann. */
    enum class InputCalculations {
        BF,
        vBF,
        Hal,
        vHal,
        Horas,
    }

    open val day: Int get() = date.day
    open val month: Int get() = date.month
    open val monthString: String get() = DEFAULT_MONTHS[date.month - 1]
    open val year: Int get() = date.year
    open val isValid: Boolean get() = true
    abstract val calcName: String

    open val formattedDate: String
        get() = if (isValid) "$day. $monthString ${abs(year)} $calcName" else "Ungültiges Datum."

    /** Rechnet das (in dieser Zeitrechnung eingegebene) Datum nach BF um; null bei ungültigem Datum. */
    protected open fun parseDate(): Date? = null

    companion object {
        val DEFAULT_MONTHS = arrayOf(
            "Praios", "Rondra", "Efferd", "Travia", "Boron", "Hesinde", "Firun",
            "Tsa", "Phex", "Peraine", "Ingerimm", "Rahja", "Namenloser",
        )

        fun getTitle(calc: Calculations): String = calc.title

        fun formatDate(date: Date, calc: Calculations): String = createDateCalc(calc, date).formattedDate

        private fun createStandardCalc(calc: Calculations, date: Date, before: Boolean): DateCalc =
            StandardCalc(date, calc.standardOffset, calc.hasYearZero, calc.standardName, before)

        fun createDateCalc(calc: InputCalculations, date: Date): DateCalc = when (calc) {
            InputCalculations.Hal -> createStandardCalc(Calculations.Hal, date, false)
            InputCalculations.vHal -> createStandardCalc(Calculations.Hal, date, true)
            InputCalculations.Horas -> createStandardCalc(Calculations.Horas, date, false)
            InputCalculations.vBF -> createStandardCalc(Calculations.BF, date, true)
            InputCalculations.BF -> createStandardCalc(Calculations.BF, date, false)
        }

        fun createDateCalc(calc: Calculations, date: Date): DateCalc = when (calc) {
            Calculations.Thorwal -> ThorwalCalc(date)
            Calculations.Gjalsker -> GjalskerCalc(date)
            Calculations.Novadis -> NovadiCalc(date)
            else -> createStandardCalc(calc, date, false)
        }

        /** Liest ein in [calc] angegebenes Datum ein und liefert es als BF-Datum, oder null, wenn es ungültig ist. */
        fun parseDate(calc: InputCalculations, day: Int, month: Int, year: Int): Date? {
            if (month !in 1..13) return null
            if (day !in 1..30) return null
            if (month == 13 && day > 5) return null
            return createDateCalc(calc, Date(day, month, year)).parseDate()
        }
    }
}

internal class StandardCalc(
    date: Date,
    private val offset: Int,
    private val hasYearZero: Boolean,
    private val name: String,
    private val dateIsBefore: Boolean,
) : DateCalc(date) {

    override val calcName: String get() = if (year < 0) "v. $name" else name

    override val year: Int
        get() {
            var year = date.year - offset
            if (year <= 0 && !hasYearZero) --year
            if (dateIsBefore) year = -year
            return year
        }

    override fun parseDate(): Date? {
        var year = date.year
        if (dateIsBefore) year = -year
        if (year == 0 && !hasYearZero) return null
        if (year < 0 && !hasYearZero) ++year
        date.year = year + offset
        return date
    }
}

internal class ThorwalCalc(date: Date) : DateCalc(date) {

    override val calcName: String get() = if (year < 0) "v. JL" else "JL"
    override val year: Int get() = date.year + 1628
    override val monthString: String get() = MONTHS[date.month - 1]

    private companion object {
        val MONTHS = arrayOf(
            "Midsonnmond", "Kornmond", "Haimamond", "Schlachtmond", "Sturmmond", "Frostmond", "Grimmfrostmond",
            "Goidmond", "Friskenmond", "Eimond", "Faramond", "Vinmond", "Hranngar",
        )
    }
}

internal class NovadiCalc(date: Date) : DateCalc(date) {

    override val month: Int get() = 0
    override val day: Int get() = 0

    private val dayInBFYear: Int get() = (date.month - 1) * 30 + date.day

    override val formattedDate: String
        get() {
            val dayInYear = // 0-basiert
                if (dayInBFYear < FIRST_DAY_IN_YEAR) 365 + dayInBFYear - FIRST_DAY_IN_YEAR else dayInBFYear - FIRST_DAY_IN_YEAR
            val period = dayInYear / 73 // 0-basiert
            val week = (dayInYear - period * 73) / 9 + period * 8 // 0-basiert
            val dayInPeriod = dayInYear % 73 // 0-basiert
            return if (dayInPeriod == 72) {
                "${period + 1}. Rastullahellah ${abs(year)} $calcName"
            } else {
                val day = (dayInYear - period * 73) % 9 // 0-basiert
                "${DAYS[day]} des ${week + 1}. Gottesnamen ${abs(year)} $calcName"
            }
        }

    override val year: Int
        get() {
            var year = date.year - 759
            if (dayInBFYear < FIRST_DAY_IN_YEAR) --year
            if (year <= 0) --year
            return year
        }

    override val calcName: String get() = if (year < 0) "v.d.O." else "Rastullah"

    private companion object {
        const val FIRST_DAY_IN_YEAR = 4 * 30 + 23
        val DAYS = arrayOf(
            "Laila-al-Kira", "Laila-al-Kadir", "Laila-al-Iqbal", "Laila-ar-Ra'ad", "Laila-ar-Rashid",
            "Laila-ash-Sharisa", "Laila-al-Mhânash", "Laila-as-Sefra'iz", "Laila-al-Hafla",
        )
    }
}

internal class GjalskerCalc(date: Date) : DateCalc(date) {

    /** Tage seit Beginn der Gjalsker Zeitrechnung (19. Ingerimm 1370 v. BF), -1 davor. */
    private val daysSinceBegin: Long = computeDaysSinceBegin(date)

    override val calcName: String get() = "gS"
    override val isValid: Boolean get() = daysSinceBegin >= 0
    override val year: Int get() = if (daysSinceBegin == -1L) -1 else (daysSinceBegin / (13 * 28) + 1).toInt()
    override val monthString: String get() = "Tag im " + MONTHS[((daysSinceBegin / 28) % 13).toInt()]
    override val day: Int get() = (daysSinceBegin % 28).toInt() + 1

    private companion object {
        val MONTHS = arrayOf(
            "Mond des Blutes", "Siegesmond", "Trauermond", "Mond des Bundes", "Mond des Schaffens",
            "Mond des Sturms", "Mond der Stille", "Mond des Hungers", "Mond der Jagd", "Göttermond",
            "Mond des Udûn", "Mond der Niederkunft", "Ahnenmond",
        )

        fun computeDaysSinceBegin(date: Date): Long {
            val beforeStartInYear = date.month < 11 || (date.month == 11 && date.day < 19)
            if (date.year < -1370 || (date.year == -1370 && beforeStartInYear)) return -1
            var fullYears = date.year + 1370
            if (beforeStartInYear) --fullYears
            var days = 365L * fullYears
            days += when {
                beforeStartInYear -> 30 * date.month + date.day
                date.day >= 19 -> 30 * (date.month - 11) + date.day - 19
                else -> 30 * (date.month - 12) + date.day + 12 // Tag < 19 und Monat >= 12
            }
            return days
        }
    }
}
