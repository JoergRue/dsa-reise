package de.joerg_ruedenauer.dsa.reise.dates;

class StandardCalc extends DateCalc {

	public StandardCalc(Date date, int offset, boolean hasYearZero, String name, boolean dateIsBefore) {
		super(date);
		m_Offset = offset;
		m_HasYearZero = hasYearZero;
		m_Name = name;
		m_DateIsBefore = dateIsBefore;
	}

	@Override
	public String getCalcName() {
		return getYear() < 0 ? "v. " + m_Name : m_Name;
	}
	
	public int getYear() {
		int year = m_Date.getYear() - m_Offset;
		if (year <= 0 && !m_HasYearZero) --year;
		if (m_DateIsBefore)
			year = -year;
		return year;		
	}

	public Date parseDate() {
		int year = m_Date.getYear();
		if (m_DateIsBefore) {
			year = -year;
		}
		if (year == 0 && !m_HasYearZero)
			return null;
		else if (year < 0 && !m_HasYearZero)
			++year;
		m_Date.setYear(year + m_Offset);
		return m_Date;
	}
	
	private final String m_Name;
	private final int m_Offset;
	private final boolean m_HasYearZero;
	private final boolean m_DateIsBefore;

}
