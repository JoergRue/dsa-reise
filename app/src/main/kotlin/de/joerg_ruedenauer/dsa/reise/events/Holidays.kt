package de.joerg_ruedenauer.dsa.reise.events

import de.joerg_ruedenauer.dsa.reise.dates.Date
import de.joerg_ruedenauer.dsa.reise.dates.Weeks

/** Aventurische Feiertage: feste Termine und solche, die von Wochentag oder Mondphase abhängen. */
object Holidays {

    private interface VariableHoliday {
        val description: String
        fun isHoliday(date: Date): Boolean
    }

    /**
     * Feiertag ab dem ersten (bzw. bei [inverse] letzten) Tag eines Monats mit Wochentag [weekDay],
     * verschoben um [startOffset] Tage und [length] Tage lang.
     */
    private class WeekDayDependingHoliday(
        private val weekDay: Int,
        private val month: Int,
        private val startOffset: Int,
        length: Int,
        override val description: String,
        private val inverse: Boolean = false,
    ) : VariableHoliday {
        private val endOffset = startOffset + length

        override fun isHoliday(date: Date): Boolean {
            if (date.month != month) return false
            var firstDay = if (inverse) 30 else 1
            while (Weeks.getWeekDay(Date(firstDay, month, date.year)) != weekDay) {
                firstDay = if (inverse) firstDay - 1 else firstDay + 1
            }
            return if (inverse) {
                date.day <= firstDay - startOffset && date.day > firstDay - endOffset
            } else {
                date.day >= firstDay + startOffset && date.day < firstDay + endOffset
            }
        }
    }

    private class MoonDependingHoliday(
        private val moonIndex: Int,
        private val month: Int,
        override val description: String,
    ) : VariableHoliday {
        override fun isHoliday(date: Date) =
            date.month == month && Weeks.getMoonIndex(date) == moonIndex && date.day < 29
    }

    private object HorasEntrueckung : VariableHoliday {
        override val description = "Horas Entrückung"
        override fun isHoliday(date: Date) =
            date.month == 9 && Weeks.getWeekDay(date) == 6 && date.day % 6 == 1
    }

    private class FixedHoliday(
        val day: Int,
        val month: Int,
        val name: String,
        val god: String = "",
        val region: String = "",
        val length: Int = 1,
        /** Erstes Jahr (BF), in dem der Feiertag begangen wird; null = schon immer. */
        val startingYear: Int? = null,
    ) {
        val description: String
            get() {
                val details = listOf(god, region).filter { it.isNotEmpty() }
                return if (details.isEmpty()) name else "$name (${details.joinToString(", ")})"
            }
    }

    private val VARIABLE_HOLIDAYS: List<VariableHoliday> = listOf(
        WeekDayDependingHoliday(7, 1, 0, 8, "Großes Turnier in Gareth"),
        WeekDayDependingHoliday(5, 1, 0, 1, "Madatag"),
        MoonDependingHoliday(14, 3, "Wahl der Fischkönigin"),
        WeekDayDependingHoliday(1, 4, 0, 7, "Markt und Spiele (Lowangen)"),
        WeekDayDependingHoliday(1, 4, 7, 14, "Immanmeisterschaften"),
        WeekDayDependingHoliday(7, 4, 0, 1, "Purgatoria", inverse = true),
        WeekDayDependingHoliday(7, 5, 7, 4, "Warenschau und große Sklavenauktion (Al'Anfa)"),
        HorasEntrueckung,
        WeekDayDependingHoliday(4, 9, 0, 1, "Avestag", inverse = true),
        WeekDayDependingHoliday(1, 9, 0, 7, "Markt und Spiele (Lowangen)", inverse = true),
        WeekDayDependingHoliday(4, 10, 0, 1, "Regatta (Zyklopeninseln)", inverse = true),
        MoonDependingHoliday(0, 11, "Bukenbrinn (Sumu, Druiden)"),
        WeekDayDependingHoliday(6, 11, 0, 7, "Warenschau (Festum)"),
    )

    private val FIXED_HOLIDAYS: List<FixedHoliday> = listOf(
        FixedHoliday(1, 1, "Hexennacht", "", "teilweise"),
        FixedHoliday(1, 1, "Sommersonnwende", "Praios"),
        FixedHoliday(2, 1, "Praiosfest und Greifenfest", "Praios", "", 2),
        FixedHoliday(3, 1, "Bärenhatz", "Praios", "Weiden"),
        FixedHoliday(7, 1, "Horas' Erscheinen", "", "Horasreich"),
        FixedHoliday(15, 1, "Bürgerheerparade", "", "Gareth", 2, 1),
        FixedHoliday(24, 1, "Aufnahmeprüfung der Beilunker Reiter", "", "", 4),
        FixedHoliday(30, 1, "Tag der Zweiten Dämonenschlacht", "", "", 1, 1),
        FixedHoliday(1, 2, "Bognerfest", "", "Olat"),
        FixedHoliday(1, 2, "Gladiatorenkämpfe", "", "Punin", 3),
        FixedHoliday(1, 2, "Theaterfestspiele", "", "Arivor, Kuslik, Vinsalt", 7),
        FixedHoliday(8, 2, "Trauertag anlässlich Bosparans Fall", "", "Horasreich", 1, 1011),
        FixedHoliday(9, 2, "Theaterfestspiele", "", "Arivor, Kuslik, Vinsalt", 22),
        FixedHoliday(5, 2, "Tag des Schwures", "Rondra"),
        FixedHoliday(6, 2, "Nationalfeiertag", "", "Mittelreich", 4, 1),
        FixedHoliday(12, 2, "Ritterturnier", "", "Baburin", 3),
        FixedHoliday(13, 2, "Ritterturnier", "", "Andergast u. Nostria", 2),
        FixedHoliday(15, 2, "Herzogenturney", "Rondra", "Trallop"),
        FixedHoliday(15, 2, "Schwertfest", "Rondra/Kor", "", 2),
        FixedHoliday(19, 2, "Maraskanisches Neujahrsfest", "Rur und Gror"),
        FixedHoliday(27, 2, "Vertreibung Fuldigors durch Horas", "", "Horasreich"),
        FixedHoliday(30, 2, "Rattenjagd und Mäusehatz", "", "Neunaugensee"),
        FixedHoliday(30, 2, "Efferdsfahrt", "", "von Prem nach Thorwal", 3),
        FixedHoliday(1, 3, "Flussweih", "Efferd", "Pandlaril"),
        FixedHoliday(1, 3, "Tag des Wassers", "Efferd/Swafnir"),
        FixedHoliday(1, 3, "Bunte Lichter von Perricum"),
        FixedHoliday(1, 3, "Flottenparade", "", "Festum"),
        FixedHoliday(9, 3, "4. Rastullahellah", "Ruhetag", "Kalifat", 1, 761),
        FixedHoliday(16, 3, "Nebelfest", "Phex"),
        FixedHoliday(30, 3, "Fischerfest", "Efferd"),
        FixedHoliday(30, 3, "Prüfungsfest", "Hesinde"),
        FixedHoliday(1, 4, "Andrafaller Holzfällerspiele", "", "Andrafall", 7),
        FixedHoliday(1, 4, "Tag der Heimkehr", "Travia"),
        FixedHoliday(1, 4, "Hexennacht", "", "teilweise"),
        FixedHoliday(1, 4, "Herbst-Tagundnachtgleiche"),
        FixedHoliday(1, 4, "Fest der eingebrachten Früchte", "Travia", "", 3),
        FixedHoliday(4, 4, "Tag der Helden", "Rondra"),
        FixedHoliday(5, 4, "Jagdturnier", "", "Zorgan"),
        FixedHoliday(12, 4, "Tag der Treue", "Travia"),
        FixedHoliday(15, 4, "Weinfeste", "Rahja", "Yaquirtal", 14),
        FixedHoliday(29, 4, "Tag des Heiligen Gilborn", "Praios"),
        FixedHoliday(30, 4, "Nacht der Ahnen", "Boron"),
        FixedHoliday(1, 5, "Totenfest", "Boron"),
        FixedHoliday(2, 5, "Gauklerfest", "", "Khunchom", 7),
        FixedHoliday(22, 5, "Borbarads Verkörperung", "", "Borbaradianer", 1, 1022),
        FixedHoliday(22, 5, "5. Rastullahellah", "", "Kalifat", 1, 761),
        FixedHoliday(22, 5, "Namensfest", "", "Nostria"),
        FixedHoliday(23, 5, "Haltag", "", "", 1, 994),
        FixedHoliday(23, 5, "Rastullahs Erscheinen", "", "Kalifat", 1, 761),
        FixedHoliday(30, 5, "Tag des Großen Schlafs", "Boron"),
        FixedHoliday(7, 6, "Rohals Verhüllung", "Hesinde/Nandus", "", 1, 590),
        FixedHoliday(20, 6, "Beginn der Opernsaison", "", "Vinsalt"),
        FixedHoliday(29, 6, "Tag der Volkskunst", "", "Liebliches Feld"),
        FixedHoliday(30, 6, "Erleuchtungsfest", "Hesinde"),
        FixedHoliday(1, 7, "Tag der Jagd", "Firun/Ifirn"),
        FixedHoliday(1, 7, "Ifirns Milde", "Firun/Ifirn", "Thorwal"),
        FixedHoliday(1, 7, "Hexennacht", "", "teilweise"),
        FixedHoliday(1, 7, "Wintersonnenwende"),
        FixedHoliday(8, 7, "Nationalfeiertag", "", "Bornland", 1, 756),
        FixedHoliday(11, 7, "Tag des Hirsches", "Firun"),
        FixedHoliday(25, 7, "Kamelrennen", "", "Mherwed"),
        FixedHoliday(30, 7, "Tag der Ifirn"),
        FixedHoliday(5, 8, "1. Rastullahellah", "Tag des Fastens", "Kalifat", 1, 761),
        FixedHoliday(19, 8, "Unabhängigkeitstag", "", "Horasreich", 1, 1011),
        FixedHoliday(27, 8, "Warenschau", "", "Riva", 5),
        FixedHoliday(30, 8, "Tag der Erneuerung", "Tsa", "", 2),
        FixedHoliday(12, 9, "Warenschau", "", "Trallop", 4),
        FixedHoliday(16, 9, "Tag des Phex"),
        FixedHoliday(18, 9, "Basiliskentag", "", "Punin, Thalusa"),
        FixedHoliday(24, 9, "Glückstag", "Phex"),
        FixedHoliday(30, 9, "Versenkungsfest", "Hesinde"),
        FixedHoliday(1, 10, "Saatfest", "Peraine"),
        FixedHoliday(1, 10, "Hexennacht", "", "teilweise"),
        FixedHoliday(1, 10, "Frühlings-Tagundnachtgleiche"),
        FixedHoliday(4, 10, "Tag der Heiligen Thalionmel", "Rondra", "", 1, 768),
        FixedHoliday(1, 10, "Gratenfelser Schützenfest", "", "alle 3 Jahre", 7),
        FixedHoliday(7, 10, "Bardentreffen", "", "Bethana/Honingen/Norburg/Zorgan im Wechsel", 6),
        FixedHoliday(18, 10, "2. Rastullahellah", "Tag der Treue", "Kalifat"),
        FixedHoliday(19, 10, "Volksfest", "", "Fasar", 6),
        FixedHoliday(26, 10, "Nacht des Haines", "", "Anchopal", 2),
        FixedHoliday(27, 10, "Maraskantag"),
        FixedHoliday(1, 11, "Tag des Feuers", "Angrosch"),
        FixedHoliday(7, 11, "Tag der Abschwörung", "Angrosch"),
        FixedHoliday(8, 11, "Tag des Aufbruchs", "Angrosch"),
        FixedHoliday(9, 11, "Tag der Strudel", "Swafnir", "Thorwal"),
        FixedHoliday(14, 11, "Ferbalosch", "", "Amboss"),
        FixedHoliday(17, 11, "Wagenrennen und Reitturniere", "", "Punin", 4),
        FixedHoliday(19, 11, "Tag der Katastrophe", "Ingerimm", "Abilacht"),
        FixedHoliday(21, 11, "Tag der Waffenschmiede", "Ingerimm"),
        FixedHoliday(21, 11, "Warenschau", "", "Angbar", 3),
        FixedHoliday(22, 11, "Trollpfortengedenken"),
        FixedHoliday(23, 11, "Borbarads Entrückung", "", "Borbaradianer", 1, 1022),
        FixedHoliday(1, 12, "Hunderennen und Volksfest", "", "Greifenfurt", 30),
        FixedHoliday(17, 12, "Sumarblot", "", "Thorwal"),
        FixedHoliday(30, 12, "Tag des Blutes", "Sumu", "Trollzacker"),
        FixedHoliday(1, 13, "3. Rastullahellah", "Tag der Rache", "Kalifat", 1, 761),
    )

    /** Feste Feiertage je (Monat, Tag), in der Reihenfolge der Liste oben. */
    private val FIXED_BY_DAY: Map<Pair<Int, Int>, List<FixedHoliday>> by lazy {
        val result = LinkedHashMap<Pair<Int, Int>, MutableList<FixedHoliday>>()
        for (holiday in FIXED_HOLIDAYS) {
            val date = Date(holiday.day, holiday.month, 0)
            repeat(holiday.length) {
                result.getOrPut(date.month to date.day) { mutableListOf() }.add(holiday)
                date.inc()
            }
        }
        result
    }

    /** Beschreibungen aller Feiertage am [date]. */
    fun getHolidays(date: Date): ArrayList<String> {
        val result = ArrayList<String>()
        FIXED_BY_DAY[date.month to date.day]?.forEach { holiday ->
            val firstYear = holiday.startingYear
            if (firstYear == null || firstYear <= date.year) result.add(holiday.description)
        }
        VARIABLE_HOLIDAYS.filter { it.isHoliday(date) }.mapTo(result) { it.description }
        return result
    }
}
