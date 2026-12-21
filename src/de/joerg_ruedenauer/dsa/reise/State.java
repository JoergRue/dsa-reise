package de.joerg_ruedenauer.dsa.reise;

import java.util.ArrayList;

import de.joerg_ruedenauer.dsa.reise.dates.Date;
import de.joerg_ruedenauer.dsa.reise.dates.DateCalc;
import de.joerg_ruedenauer.dsa.reise.events.RandomEvents;
import de.joerg_ruedenauer.dsa.reise.weather.Climate;
import de.joerg_ruedenauer.dsa.reise.weather.Weather;

public class State {

	public Date getDate() {
		return m_Date;
	}
	
	public void setDate(Date date, boolean addOldDateToHistory) {
		if (addOldDateToHistory) {
			m_History.add(new Date(m_Date.getDay(), m_Date.getMonth(), m_Date.getYear()));
		}
		m_Date = date;
	}
	
	public void incDate(boolean addOldDateToHistory) {
		if (addOldDateToHistory) {
			m_History.add(new Date(m_Date.getDay(), m_Date.getMonth(), m_Date.getYear()));
		}
		m_Date.inc();
	}
	
	public void decDate(boolean addOldDateToHistory) {
		if (addOldDateToHistory) {
			m_History.add(new Date(m_Date.getDay(), m_Date.getMonth(), m_Date.getYear()));
		}
		m_Date.dec();
	}
	
	public boolean historyBack() {
		if (m_History.size() > 0) {
			m_Date = m_History.get(m_History.size() - 1);
			m_History.remove(m_History.size() - 1);
			return true;
		}
		else 
			return false;
	}
	
	public Weather getWeather() {
		return m_Weather;
	}
	
	public void setWeather(Weather weather) {
		m_Weather = weather;
	}
	
	public Weather getLastWeather() {
		return m_LastWeather;
	}
	
	public void setLastWeather(Weather weather) {
		m_LastWeather = weather;
	}
	
	public DateCalc.InputCalculations getInputCalc() {
		return m_InputCalc;
	}
	
	public void setInputCalc(DateCalc.InputCalculations calc) {
		m_InputCalc = calc;
	}
	
	public Climate.Rules getClimateRule() {
		return m_ClimateRule;
	}
	
	public void setClimateRule(Climate.Rules rule) {
		m_ClimateRule = rule;
	}
	
	public int getClimate() {
		return m_ClimateZone;
	}
	
	public void setClimate(int climate) {
		m_ClimateZone = climate;
	}
	
	public RandomEvents.EventCategories getRandomEventCategory() {
		return m_RandomEventCategory;
	}
	
	public void setRandomEventCategory(RandomEvents.EventCategories category) {
		m_RandomEventCategory = category;
	}
	
	public static State getInstance() {
		if (s_Instance == null) {
			s_Instance = new State();
		}
		return s_Instance;
	}
	
	private State() {
		m_Date = new Date(1, 1, 1034);
		m_InputCalc = DateCalc.InputCalculations.BF;
		m_History = new ArrayList<Date>();
	}
	
	private Date m_Date;
	private DateCalc.InputCalculations m_InputCalc;
	private Climate.Rules m_ClimateRule;
	private Weather m_Weather;
	private Weather m_LastWeather;
	private int m_ClimateZone;
	private RandomEvents.EventCategories m_RandomEventCategory;
	
	private ArrayList<Date> m_History;
	
	private static State s_Instance;
}
