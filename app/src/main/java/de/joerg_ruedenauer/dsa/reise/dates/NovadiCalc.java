package de.joerg_ruedenauer.dsa.reise.dates;

class NovadiCalc extends DateCalc {

	public NovadiCalc(Date date) {
		super(date);
	}
	
	public int getMonth() {
		return 0;
	}
	
	public int getDay() {
		return 0;
	}
	
	public String getFormattedDate() {
		int dayInBFYear = (m_Date.getMonth() - 1) * 30 + m_Date.getDay();
		int firstDayInYear = 4 * 30 + 23;
		int dayInYear = (dayInBFYear < firstDayInYear) ? 365 + dayInBFYear - firstDayInYear : dayInBFYear - firstDayInYear; // 0-based!
		int period = dayInYear / 73; // 0-based!
		int week = (dayInYear - period * 73) / 9 + period * 8; // 0-based!
		int dayInPeriod = dayInYear % 73; // 0-based!
		if (dayInPeriod == 72) 
			return (period + 1) + ". Rastullahellah " + Math.abs(getYear()) + " " + getCalcName();
		else {
			int day = (dayInYear - period * 73) % 9; // 0-based!
			return days[day] + " des " + (week + 1) + ". Gottesnamen " + Math.abs(getYear()) + " " + getCalcName();
		}
	}
	
	public int getYear() {
		int dayInBFYear = (m_Date.getMonth() - 1) * 30 + m_Date.getDay();
		int firstDayInYear = 4 * 30 + 23;
		int year = m_Date.getYear() - 759;
		if (dayInBFYear < firstDayInYear) --year;
		if (year <= 0) --year;
		return year;
	}

	@Override
	public String getCalcName() {
		return getYear() < 0 ? "v.d.O." : "Rastullah";
	}
	
	private static String[] days = 
	{
		"Laila-al-Kira",
		"Laila-al-Kadir",
		"Laila-al-Iqbal",
		"Laila-ar-Ra'ad",
		"Laila-ar-Rashid",
		"Laila-ash-Sharisa",
		"Laila-al-Mhânash",
		"Laila-as-Sefra'iz",
		"Laila-al-Hafla"
	};

}
