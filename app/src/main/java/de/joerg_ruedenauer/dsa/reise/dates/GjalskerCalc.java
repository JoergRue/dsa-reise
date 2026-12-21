package de.joerg_ruedenauer.dsa.reise.dates;

class GjalskerCalc extends DateCalc {

	@Override
	public String getCalcName() {
		return "gS";
	}
	
	public boolean isValid() {
		return m_DaysSinceBegin >= 0;
	}
	
	public GjalskerCalc(Date date) {
		super(date);
		if (date.getYear() < -1370)
			m_DaysSinceBegin = -1;
		else if (date.getYear() == -1370 && date.getMonth() < 11)
			m_DaysSinceBegin = -1;
		else if (date.getYear() == -1370 && date.getMonth() == 11 && date.getDay() < 19)
			m_DaysSinceBegin = -1;
		else
		{
			int fullYears = date.getYear() + 1370;
			if (date.getMonth() < 11 || (date.getMonth() == 11 && date.getDay() < 19)) {
				--fullYears;
			}
			m_DaysSinceBegin = 365 * (long)fullYears;
			if (date.getMonth() < 11 || (date.getMonth() == 11 && date.getDay() < 19)) {
				m_DaysSinceBegin += 30 * date.getMonth() + date.getDay();
			}
			else if (date.getDay() >= 19) {
				m_DaysSinceBegin += 30 * (date.getMonth() - 11) + date.getDay() - 19;
			}
			else { // day < 19 && month >= 12
				m_DaysSinceBegin += 30 * (date.getMonth() - 12) + date.getDay() + 12;
			}
		}
	}
	
	public int getYear() {
		return (int) (m_DaysSinceBegin == -1 ? -1 : m_DaysSinceBegin / (13 * 28) + 1);
	}
	
	public String getMonthString() {
		return "Tag im " + months[(int)((m_DaysSinceBegin / 28) % 13)];
	}
	
	public int getDay() {
		return (int)(m_DaysSinceBegin % 28) + 1;
	}
	
	private long m_DaysSinceBegin;

	private String[] months = 
	{
			"Mond des Blutes",
			"Siegesmond",
			"Trauermond",
			"Mond des Bundes",
			"Mond des Schaffens",
			"Mond des Sturms",
			"Mond der Stille",
			"Mond des Hungers",
			"Mond der Jagd",
			"Göttermond",
			"Mond des Udûn",
			"Mond der Niederkunft",
			"Ahnenmond"
	};
}
