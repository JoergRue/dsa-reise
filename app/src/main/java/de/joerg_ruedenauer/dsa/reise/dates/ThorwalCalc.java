package de.joerg_ruedenauer.dsa.reise.dates;

class ThorwalCalc extends DateCalc {

	public ThorwalCalc(Date date) {
		super(date);
	}

	@Override
	public String getCalcName() {
		return getYear() < 0 ? "v. JL" : "JL";
	}
	
	public int getYear() {
		return m_Date.getYear() + 1628;
	}
	
	public String getMonthString() {
		return months[m_Date.getMonth() - 1];
	}
	
	private static String[] months =
	{
		"Midsonnmond",
		"Kornmond",
		"Haimamond",
		"Schlachtmond",
		"Sturmmond",
		"Frostmond",
		"Grimmfrostmond",
		"Goidmond",
		"Friskenmond",
		"Eimond",
		"Faramond",
		"Vinmond",
		"Hranngar"
	};

}
