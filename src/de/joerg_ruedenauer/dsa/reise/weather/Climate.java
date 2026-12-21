package de.joerg_ruedenauer.dsa.reise.weather;

public abstract class Climate {
	
	public static String[] getZoneTitles() {
		if (sCurrentClimateRules == null) {
			sCurrentClimateRules = new WegeDesMeistersClimate();
		}
		return sCurrentClimateRules.doGetZoneTitles();
	}
	
	public static String getZoneTitle(int zone) {
		return getZoneTitles()[zone];
	}
	
	public static int getDefaultZone() {
		if (sCurrentClimateRules == null) {
			sCurrentClimateRules = new WegeDesMeistersClimate();
		}
		return sCurrentClimateRules.doGetDefaultZone();
	}
	
	protected abstract String[] doGetZoneTitles();
	protected abstract int doGetDefaultZone(); 
	protected abstract Weather doRollWeather(int zone, int month);
	protected abstract Weather doChangeWeather(Weather oldWeather, int zone, int month);
	protected abstract int doGetImageId(Weather weather, int defaultId);
	
	private static Climate sCurrentClimateRules;
	
	public static Weather rollWeather(int zone, int month) {
		if (sCurrentClimateRules == null) {
			sCurrentClimateRules = new WegeDesMeistersClimate();
		}
		return sCurrentClimateRules.doRollWeather(zone, month);
	}
	
	public static Weather changeWeather(Weather oldWeather, int zone, int month) {
		if (sCurrentClimateRules == null) {
			sCurrentClimateRules = new WegeDesMeistersClimate();
		}
		return sCurrentClimateRules.doChangeWeather(oldWeather, zone, month);
	}
	
	public static int getImageId(Weather weather, int defaultId) {
		if (sCurrentClimateRules == null) {
			return defaultId;
		}
		return sCurrentClimateRules.doGetImageId(weather, defaultId);
	}
	
	public enum Rules {
		WegeDesMeisters,
		WegeDesEntdeckers
	}
	
	public static void setRules(Rules rules)
	{
		if (rules == Rules.WegeDesMeisters) {
			sCurrentClimateRules = new WegeDesMeistersClimate();
		}
		else {
			sCurrentClimateRules = new WegeDesEntdeckersClimate();
		}
	}
}

