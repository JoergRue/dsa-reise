package de.joerg_ruedenauer.dsa.reise.dates

/** Wochentage und Mondphasen zu einem BF-Datum. */
object Weeks {

    private val WEEK_DAY_NAMES = arrayOf(
        "Rohalstag", "Feuertag", "Wassertag", "Windstag", "Erdstag", "Markttag", "Praiostag",
    )

    private val MOON_PHASE_NAMES = arrayOf(
        "Mondphase des Kelches", "Mondphase des Rades", "Mondphase des Helms", "Mondphase der Toten Mada",
    )

    private fun yearIndex(date: Date): Int {
        val halYear = date.year - 993
        val offset = (-halYear) % 28
        return if (offset == 0) 0 else 28 - offset
    }

    private fun monthIndex(date: Date): Int = (date.month - 1) * 2

    private fun dayIndex(date: Date): Int = yearIndex(date) + monthIndex(date) + date.day

    /** Wochentag 1 (Rohalstag) bis 7 (Praiostag). */
    fun getWeekDay(date: Date): Int = ((dayIndex(date) % 7) + 4) % 7 + 1

    fun getWeekDayString(date: Date): String = WEEK_DAY_NAMES[getWeekDay(date) - 1]

    /** Index 0..27 des Mondbilds. */
    fun getMoonIndex(date: Date): Int = ((dayIndex(date) % 28) + 14) % 28

    fun getMoonPhase(date: Date): String {
        var phaseDay = dayIndex(date) % 28
        if (phaseDay == 0) phaseDay = 28
        val week = if (phaseDay < 4) 3 else (phaseDay - 4) / 7
        return MOON_PHASE_NAMES[week]
    }
}
