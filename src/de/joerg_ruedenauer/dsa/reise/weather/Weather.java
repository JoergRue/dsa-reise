package de.joerg_ruedenauer.dsa.reise.weather;

import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

public abstract class Weather {
	
	public abstract void save(Editor editor, String prefix);
	
	public abstract String getDescription();
	public abstract int getImgId();
	
	public abstract double getMaxTemp();
	public abstract double getMinTemp();
	
	public abstract String getWindDesc();
	
	public abstract String getAdditionalLabel();
	public abstract String getAdditionalDesc();
	
	protected static String RULES = "WEATHER_RULES";

	public static Weather load(SharedPreferences prefs, String prefix) {
		int rules = prefs.getInt(RULES + prefix, 0);
		if (rules == 1) {
			return WegeDesEntdeckersWeather.load(prefs, prefix);
		}
		else {
			return WegeDesMeistersWeather.load(prefs, prefix);
		}
	}
	
}
