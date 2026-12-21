package de.joerg_ruedenauer.dsa.reise.dates;

public abstract class DateCalc {

	public enum Calculations
	{
		BF,
		Hal,
		Horas,
		AlAnfa,
		Novadis,
		NostriaAndergast,
		Thorwal,
		Gjalsker,
		Amazonen
	}
	
	private static String[] sCalcNames = 
	{
		"BF",
		"Hal",
		"Horas",
		"Al'Anfa",
		"Novadis",
		"Nostria / Andergast",
		"Thorwal",
		"Gjalskerland",
		"Amazonen"
	};
	
	private static String[] sStandardNames = 
	{
		"BF",
		"Hal",
		"Horas",
		"GE",
		"",
		"d.U.",
		"",
		"",
		"Kurkum"
	};
	
	private static boolean[] sYearNulls = 
	{
		true,
		true,
		false,
		false,
		false,
		true,
		false,
		false,
		true
	};
	
	private static int[] sStandardOffsets = 
	{
		0,
		993,
		-1492,
		685,
		0,
		-854,
		0,
		0,
		415
	};
	
	public enum InputCalculations {
		BF,
		vBF,
		Hal,
		vHal,
		Horas
	}
	
	public static String getTitle(Calculations calc) {
		return sCalcNames[calc.ordinal()];
	}
	
	public static String formatDate(Date date, Calculations calc) {
		return createDateCalc(calc, date).getFormattedDate();
	}
	
	private static DateCalc createStandardCalc(Calculations calc, Date date, boolean before) {
		int index = calc.ordinal();
		return new StandardCalc(date, sStandardOffsets[index], sYearNulls[index], sStandardNames[index], before);
	}
	
	public static DateCalc createDateCalc(InputCalculations calc, Date date) {
		switch (calc) {
		case Hal:
			return createStandardCalc(Calculations.Hal, date, false);
		case vHal:
			return createStandardCalc(Calculations.Hal, date, true);
		case Horas:
			return createStandardCalc(Calculations.Horas, date, false);
		case vBF:
			return createStandardCalc(Calculations.BF, date, true);
		case BF:
		default:
			return createStandardCalc(Calculations.BF, date, false);
		}
	}
	
	public static DateCalc createDateCalc(Calculations calc, Date date) {
		switch (calc) {
		case BF:
		case Hal:
		case Horas:
		case AlAnfa:
		case NostriaAndergast:
		case Amazonen:
			return createStandardCalc(calc, date, false);
		case Thorwal:
			return new ThorwalCalc(date);
		case Gjalsker:
			return new GjalskerCalc(date);
		case Novadis:
			return new NovadiCalc(date);
		default:
			return createStandardCalc(Calculations.BF, date, false);
		}
	}
	
	public static Date parseDate(InputCalculations calc, int day, int month, int year) {
		if (month < 1 || month > 13) {
			return null;
		}
		if (day < 1 || day > 30) {
			return null;
		}
		if (month == 13 && day > 5) {
			return null;
		}
		Date date = new Date(day, month, year);
		DateCalc dateCalc = createDateCalc(calc, date);
		return dateCalc.parseDate();
	}
	
	public String getFormattedDate() {
		if (isValid()) {
			return getDay() + ". " + getMonthString() + " " + Math.abs(getYear()) + " " + getCalcName();
		}
		else {
			return "Ungültiges Datum.";
		}
	}
	
	protected Date m_Date;
	
	protected DateCalc(Date date) {
		m_Date = date;
	}
	
	public int getDay() {
		return m_Date.getDay();
	}
	
	public int getMonth() {
		return m_Date.getMonth();
	}
	
	public String getMonthString() {
		return defaultMonths[m_Date.getMonth() - 1];
	}
	
	public int getYear() {
		return m_Date.getYear();
	}
	
	public boolean isValid() {
		return true;
	}
	
	protected Date parseDate() {
		return null;
	}
	
	public abstract String getCalcName();
	
	protected static String[] defaultMonths = 
	{
			"Praios",
			"Rondra",
			"Efferd",
			"Travia",
			"Boron",
			"Hesinde",
			"Firun",
			"Tsa",
			"Phex",
			"Peraine",
			"Ingerimm",
			"Rahja",
			"Namenloser"
	};
}
