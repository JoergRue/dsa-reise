package de.joerg_ruedenauer.dsa.reise.dates;

public class Weeks {

	private static int getYearIndex(Date date) {
		int halYear = date.getYear() - 993;
		int offset = (-halYear) % 28;
		return offset == 0 ? 0 : 28 - offset;
	}
	
	private static int getMonthIndex(Date date) {
		return (date.getMonth() - 1) * 2;
	}
	
	private static String[] sWeekDayNames = 
	{
		"Rohalstag",
		"Feuertag",
		"Wassertag",
		"Windstag",
		"Erdstag",
		"Markttag",
		"Praiostag",
	};
	
	private static int getDayIndex(Date date) {
		return getYearIndex(date) + getMonthIndex(date) + date.getDay();
	}
	
	public static int getWeekDay(Date date) {
		return ((getDayIndex(date) % 7) + 4) % 7 + 1;
	}
	
	public static String getWeekDayString(Date date) {
		return sWeekDayNames[getWeekDay(date) - 1];
	}
	
	public static int getMoonIndex(Date date) {
		return ((getDayIndex(date) % 28) + 14) % 28;
	}
	
	private static String[] sMoonPhaseNames = 
	{
		"Mondphase des Kelches",
		"Mondphase des Rades",
		"Mondphase des Helms",
		"Mondphase der Toten Mada"
	};
	
	public static String getMoonPhase(Date date) {
		int index = getDayIndex(date);
		int phaseDay = index % 28;
		if (phaseDay == 0)
			phaseDay = 28;
		int week = (phaseDay - 4) / 7;
		if (phaseDay < 4) 
			week = 3;
		return sMoonPhaseNames[week];
	}
}
