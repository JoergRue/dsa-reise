package de.joerg_ruedenauer.dsa.reise.dates;

public class Date {

	private int m_Day;
	private int m_Month;
	private int m_Year;
	
	public Date(int day, int month, int year) {
		m_Day = day;
		m_Month = month;
		m_Year = year;
	}
	
	public int getDay() {
		return m_Day;
	}
	public void setDay(int day) {
		this.m_Day = day;
	}
	public int getMonth() {
		return m_Month;
	}
	public void setMonth(int month) {
		this.m_Month = month;
	}
	public int getYear() {
		return m_Year;
	}
	public void setYear(int year) {
		this.m_Year = year;
	}
	
	public void inc() {
		++m_Day;
		if (m_Day == 31 || (m_Day == 6 && m_Month == 13)) {
			m_Day = 1;
			++m_Month;
			if (m_Month == 14) {
				m_Month = 1;
				++m_Year;
			}
		}
	}
	
	public void dec() {
		--m_Day;
		if (m_Day == 0) {
			--m_Month;
			if (m_Month == 0) {
				m_Month = 13;
				--m_Year;
			}
			m_Day = (m_Month == 13) ? 5 : 30;
		}
	}
}
