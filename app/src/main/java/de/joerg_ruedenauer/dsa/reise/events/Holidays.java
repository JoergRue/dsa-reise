package de.joerg_ruedenauer.dsa.reise.events;

import java.util.ArrayList;
import java.util.HashMap;

import de.joerg_ruedenauer.dsa.reise.dates.Date;
import de.joerg_ruedenauer.dsa.reise.dates.Weeks;

public class Holidays {
	
	private static Holidays sInstance = null;
	
	public static Holidays getInstance() {
		if (sInstance == null) {
			sInstance = new Holidays();
		}
		return sInstance;
	}
	
	private HashMap<Integer, HashMap<Integer, ArrayList<FixedHoliday>>> fixedHolidays;
	private IVariableHoliday[] variableHolidays;
	
	private Holidays() {
		fixedHolidays = new HashMap<Integer, HashMap<Integer, ArrayList<FixedHoliday>>>();
		for (FixedHoliday holiday : createFixedHolidays()) {
			Date date = new Date(holiday.getDay(), holiday.getMonth(), 0);
			for (int i = 0; i < holiday.getLength(); ++i) {
				if (!fixedHolidays.containsKey(date.getMonth())) {
					fixedHolidays.put(date.getMonth(), new HashMap<Integer, ArrayList<FixedHoliday>>());
				}
				HashMap<Integer, ArrayList<FixedHoliday>> monthMap = fixedHolidays.get(date.getMonth());
				if (!monthMap.containsKey(date.getDay())) {
					monthMap.put(date.getDay(), new ArrayList<FixedHoliday>());
				}
				monthMap.get(date.getDay()).add(holiday);	
				date.inc();
			}
		}
		variableHolidays = createVariableHolidays();
	}
	
	public ArrayList<String> getHolidays(Date date) {
		ArrayList<String> result = new ArrayList<String>();
		if (fixedHolidays.containsKey(date.getMonth())) {
			HashMap<Integer, ArrayList<FixedHoliday>> monthMap = fixedHolidays.get(date.getMonth());
			if (monthMap.containsKey(date.getDay())) {
				for (FixedHoliday holiday : monthMap.get(date.getDay())) {
					Integer firstYear = holiday.getStartingYear();
					if (firstYear == null || firstYear.intValue() <= date.getYear()) {
						result.add(holiday.getDescription());
					}
				}
			}
		}
		for (IVariableHoliday holiday : variableHolidays) {
			if (holiday.isHoliday(date)) {
				result.add(holiday.getDescription());
			}
		}
		return result;
	}
	
	private static interface IVariableHoliday {
		boolean isHoliday(Date date);
		String getDescription();
	}
	
	private static class WeekDayDependingHoliday implements IVariableHoliday {
		private int weekDay;
		private int month;
		private int startOffset;
		private int endOffset;
		private String description;
		private boolean isInverse;
		
		public WeekDayDependingHoliday(int day, int month, int start, int length, String desc) {
			this(day, month, start, length, desc, false);
		}
		
		public WeekDayDependingHoliday(int day, int month, int start, int length, String desc, boolean inverse) {
			weekDay = day;
			this.month = month;
			startOffset = start;
			endOffset  = start + length;
			description = desc;
			isInverse = inverse;
		}
		
		public boolean isHoliday(Date date) {
			if (date.getMonth() != month)
				return false;
			int firstDay = isInverse ? 30 : 1;
			while (Weeks.getWeekDay(new Date(firstDay, month, date.getYear())) != weekDay)
				firstDay = isInverse ? firstDay - 1 : firstDay + 1;
			if (isInverse) {
				return date.getDay() <= firstDay - startOffset && date.getDay() > firstDay - endOffset; 
			}
			else {
				return date.getDay() >= firstDay + startOffset && date.getDay() < firstDay + endOffset;
			}
		}
		
		public String getDescription() {
			return description;
		}
	}
	
	private static class MoonDependingHoliday implements IVariableHoliday {
		private int month;
		private int moonIndex;
		private String description;
		
		public MoonDependingHoliday(int moonIndex, int month, String desc) {
			this.month = month;
			this.moonIndex = moonIndex;
			this.description = desc;
		}
		
		public boolean isHoliday(Date date) {
			return date.getMonth() == month && Weeks.getMoonIndex(date) == moonIndex && date.getDay() < 29;
		}
		
		public String getDescription() {
			return description;
		}
	}
	
	private static class HorasEntrueckung implements IVariableHoliday {
		public boolean isHoliday(Date date) {
			return date.getMonth() == 9 && Weeks.getWeekDay(date) == 6 && (date.getDay() % 6 == 1);
		}
		
		public String getDescription() {
			return "Horas Entrückung";
		}
	}
	
	private IVariableHoliday[] createVariableHolidays() {
		IVariableHoliday[] result = 
		{
				new WeekDayDependingHoliday(7, 1, 0, 8, "Großes Turnier in Gareth"),
				new WeekDayDependingHoliday(5, 1, 0, 1, "Madatag"),
				new MoonDependingHoliday(14, 3, "Wahl der Fischkönigin"),
				new WeekDayDependingHoliday(1, 4, 0, 7, "Markt und Spiele (Lowangen)"),
				new WeekDayDependingHoliday(1, 4, 7, 14, "Immanmeisterschaften"),
				new WeekDayDependingHoliday(7, 4, 0, 1, "Purgatoria", true),
				new WeekDayDependingHoliday(7, 5, 7, 4, "Warenschau und große Sklavenauktion (Al'Anfa)"),
				new HorasEntrueckung(),
				new WeekDayDependingHoliday(4, 9, 0, 1, "Avestag", true),
				new WeekDayDependingHoliday(1, 9, 0, 7, "Markt und Spiele (Lowangen)", true),
				new WeekDayDependingHoliday(4, 10, 0, 1, "Regatta (Zyklopeninseln)", true),
				new MoonDependingHoliday(0, 11, "Bukenbrinn (Sumu, Druiden)"),
				new WeekDayDependingHoliday(6, 11, 0, 7, "Warenschau (Festum)")
		};
		return result;
	}

	private static class FixedHoliday
	{
		private int day;
		private int month;
		private String name;
		private String god;
		private String region;
		private int length;
		private Integer startingYear;
		
		public int getDay() {
			return day;
		}
		public int getMonth() {
			return month;
		}
		public String getName() {
			return name;
		}
		public String getGod() {
			return god;
		}
		public String getRegion() {
			return region;
		}
		
		public int getLength() {
			return length;
		}
		
		public Integer getStartingYear() {
			return startingYear;
		}
		
		public String getDescription() {
			String desc = getName();
			if (getRegion().length() > 0 || getGod().length() > 0) {
				desc += " (";
				if (getGod().length() > 0) {
					desc += getGod();
					if (getRegion().length() > 0) {
						desc += ", ";
					}
				}
				if (getRegion().length() > 0) {
					desc += getRegion();
				}
				desc += ")";
			}
			return desc;
		}
		
		public FixedHoliday(int day, int month, String name) {
			this(day, month, name, "", "", 1, null);
		}
		
		public FixedHoliday(int day, int month, String name, String god) {
			this(day, month, name, god, "", 1, null);
		}
		
		public FixedHoliday(int day, int month, String name, String god, String region) {
			this(day, month, name, god, region, 1, null);
		}
		
		public FixedHoliday(int day, int month, String name, String god, String region, int length) {
			this(day, month, name, god, region, length, null);
		}
		
		public FixedHoliday(int day, int month, String name, String god, String region, int length, Integer startingYear) {
			this.day = day;
			this.month = month;
			this.name = name;
			this.god = god;
			this.region = region;
			this.length = length;
			this.startingYear = startingYear;
		}
	}
	
	private static final FixedHoliday[] createFixedHolidays() {
		FixedHoliday[] result = 
		{
				new FixedHoliday(1, 1, "Hexennacht", "", "teilweise"),
				new FixedHoliday(1, 1, "Sommersonnwende", "Praios"),
				new FixedHoliday(2, 1, "Praiosfest und Greifenfest", "Praios", "", 2),
				new FixedHoliday(3, 1, "Bärenhatz", "Praios", "Weiden"),
				new FixedHoliday(7, 1, "Horas' Erscheinen", "", "Horasreich"),
				new FixedHoliday(15, 1, "Bürgerheerparade", "", "Gareth", 2, 1),
				new FixedHoliday(24, 1, "Aufnahmeprüfung der Beilunker Reiter", "", "", 4),
				new FixedHoliday(30, 1, "Tag der Zweiten Dämonenschlacht", "", "", 1, 1),
				new FixedHoliday(1, 2, "Bognerfest", "", "Olat"),
				new FixedHoliday(1, 2, "Gladiatorenkämpfe", "", "Punin", 3),
				new FixedHoliday(1, 2, "Theaterfestspiele", "", "Arivor, Kuslik, Vinsalt", 7),
				new FixedHoliday(8, 2, "Trauertag anlässlich Bosparans Fall", "", "Horasreich", 1, 1011),
				new FixedHoliday(9, 2, "Theaterfestspiele", "", "Arivor, Kuslik, Vinsalt", 22),
				new FixedHoliday(5, 2, "Tag des Schwures", "Rondra"),
				new FixedHoliday(6, 2, "Nationalfeiertag", "", "Mittelreich", 4, 1),
				new FixedHoliday(12, 2, "Ritterturnier", "", "Baburin", 3),
				new FixedHoliday(13, 2, "Ritterturnier", "", "Andergast u. Nostria", 2),
				new FixedHoliday(15, 2, "Herzogenturney", "Rondra", "Trallop"),
				new FixedHoliday(15, 2, "Schwertfest", "Rondra/Kor", "", 2),
				new FixedHoliday(19, 2, "Maraskanisches Neujahrsfest", "Rur und Gror"),
				new FixedHoliday(27, 2, "Vertreibung Fuldigors durch Horas", "", "Horasreich"),
				new FixedHoliday(30, 2, "Rattenjagd und Mäusehatz", "", "Neunaugensee"),
				new FixedHoliday(30, 2, "Efferdsfahrt", "", "von Prem nach Thorwal", 3),
				new FixedHoliday(1, 3, "Flussweih", "Efferd", "Pandlaril"),
				new FixedHoliday(1, 3, "Tag des Wassers", "Efferd/Swafnir"),
				new FixedHoliday(1, 3, "Bunte Lichter von Perricum"),
				new FixedHoliday(1, 3, "Flottenparade", "", "Festum"),
				new FixedHoliday(9, 3, "4. Rastullahellah", "Ruhetag", "Kalifat", 1, 761),
				new FixedHoliday(16, 3, "Nebelfest", "Phex"),
				new FixedHoliday(30, 3, "Fischerfest", "Efferd"),
				new FixedHoliday(30, 3, "Prüfungsfest", "Hesinde"),
				new FixedHoliday(1, 4, "Andrafaller Holzfällerspiele", "", "Andrafall", 7),
				new FixedHoliday(1, 4, "Tag der Heimkehr", "Travia"),
				new FixedHoliday(1, 4, "Hexennacht", "", "teilweise"),
				new FixedHoliday(1, 4, "Herbst-Tagundnachtgleiche"),
				new FixedHoliday(1, 4, "Fest der eingebrachten Früchte", "Travia", "", 3),
				new FixedHoliday(4, 4, "Tag der Helden", "Rondra"),
				new FixedHoliday(5, 4, "Jagdturnier", "", "Zorgan"),
				new FixedHoliday(12, 4, "Tag der Treue", "Travia"),
				new FixedHoliday(15, 4, "Weinfeste", "Rahja", "Yaquirtal", 14),
				new FixedHoliday(29, 4, "Tag des Heiligen Gilborn", "Praios"),
				new FixedHoliday(30, 4, "Nacht der Ahnen", "Boron"),
				new FixedHoliday(1, 5, "Totenfest", "Boron"),
				new FixedHoliday(2, 5, "Gauklerfest", "", "Khunchom", 7),
				new FixedHoliday(22, 5, "Borbarads Verkörperung", "", "Borbaradianer", 1, 1022),
				new FixedHoliday(22, 5, "5. Rastullahellah", "", "Kalifat", 1, 761),
				new FixedHoliday(22, 5, "Namensfest", "", "Nostria"),
				new FixedHoliday(23, 5, "Haltag", "", "", 1, 994),
				new FixedHoliday(23, 5, "Rastullahs Erscheinen", "", "Kalifat", 1, 761),
				new FixedHoliday(30, 5, "Tag des Großen Schlafs", "Boron"),
				new FixedHoliday(7, 6, "Rohals Verhüllung", "Hesinde/Nandus", "", 1, 590),
				new FixedHoliday(20, 6, "Beginn der Opernsaison", "", "Vinsalt"),
				new FixedHoliday(29, 6, "Tag der Volkskunst", "", "Liebliches Feld"),
				new FixedHoliday(30, 6, "Erleuchtungsfest", "Hesinde"),
				new FixedHoliday(1, 7, "Tag der Jagd", "Firun/Ifirn"),
				new FixedHoliday(1, 7, "Ifirns Milde", "Firun/Ifirn", "Thorwal"),
				new FixedHoliday(1, 7, "Hexennacht", "", "teilweise"),
				new FixedHoliday(1, 7, "Wintersonnenwende"),
				new FixedHoliday(8, 7, "Nationalfeiertag", "", "Bornland", 1, 756),
				new FixedHoliday(11, 7, "Tag des Hirsches", "Firun"),
				new FixedHoliday(25, 7, "Kamelrennen", "", "Mherwed"),
				new FixedHoliday(30, 7, "Tag der Ifirn"),
				new FixedHoliday(5, 8, "1. Rastullahellah", "Tag des Fastens", "Kalifat", 1, 761),
				new FixedHoliday(19, 8, "Unabhängigkeitstag", "", "Horasreich", 1, 1011),
				new FixedHoliday(27, 8, "Warenschau", "", "Riva", 5),
				new FixedHoliday(30, 8, "Tag der Erneuerung", "Tsa", "", 2),
				new FixedHoliday(12, 9, "Warenschau", "", "Trallop", 4),
				new FixedHoliday(16, 9, "Tag des Phex"),
				new FixedHoliday(18, 9, "Basiliskentag", "", "Punin, Thalusa"),
				new FixedHoliday(24, 9, "Glückstag", "Phex"),
				new FixedHoliday(30, 9, "Versenkungsfest", "Hesinde"),
				new FixedHoliday(1, 10, "Saatfest", "Peraine"),
				new FixedHoliday(1, 10, "Hexennacht", "", "teilweise"),
				new FixedHoliday(1, 10, "Frühlings-Tagundnachtgleiche"),
				new FixedHoliday(4, 10, "Tag der Heiligen Thalionmel", "Rondra", "", 1, 768),
				new FixedHoliday(1, 10, "Gratenfelser Schützenfest", "", "alle 3 Jahre", 7),
				new FixedHoliday(7, 10, "Bardentreffen", "", "Bethana/Honingen/Norburg/Zorgan im Wechsel", 6),
				new FixedHoliday(18, 10, "2. Rastullahellah", "Tag der Treue", "Kalifat"),
				new FixedHoliday(19, 10, "Volksfest", "", "Fasar", 6),
				new FixedHoliday(26, 10, "Nacht des Haines", "", "Anchopal", 2),
				new FixedHoliday(27, 10, "Maraskantag"),
				new FixedHoliday(1, 11, "Tag des Feuers", "Angrosch"),
				new FixedHoliday(7, 11, "Tag der Abschwörung", "Angrosch"),
				new FixedHoliday(8, 11, "Tag des Aufbruchs", "Angrosch"),
				new FixedHoliday(9, 11, "Tag der Strudel", "Swafnir", "Thorwal"),
				new FixedHoliday(14, 11, "Ferbalosch", "", "Amboss"),
				new FixedHoliday(17, 11, "Wagenrennen und Reitturniere", "", "Punin", 4),
				new FixedHoliday(19, 11, "Tag der Katastrophe", "Ingerimm", "Abilacht"),
				new FixedHoliday(21, 11, "Tag der Waffenschmiede", "Ingerimm"),
				new FixedHoliday(21, 11, "Warenschau", "", "Angbar", 3),
				new FixedHoliday(22, 11, "Trollpfortengedenken"),
				new FixedHoliday(23, 11, "Borbarads Entrückung", "", "Borbaradianer", 1, 1022),
				new FixedHoliday(1, 12, "Hunderennen und Volksfest", "", "Greifenfurt", 30),
				new FixedHoliday(17, 12, "Sumarblot", "", "Thorwal"),
				new FixedHoliday(30, 12, "Tag des Blutes", "Sumu", "Trollzacker"),
				new FixedHoliday(1, 13, "3. Rastullahellah", "Tag der Rache", "Kalifat", 1, 761)
		};
		return result;
	};
}
